package com.digitalpartner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.digitalpartner.bankingapp.BankappApplication;
import com.digitalpartner.bankingapp.atm.AtmApiKeyFilter;
import com.digitalpartner.bankingapp.auth.config.InternalApiKeyFilter;
import com.digitalpartner.bankingapp.auth.entity.BankUser;
import com.digitalpartner.bankingapp.auth.entity.BankUserRole;
import com.digitalpartner.bankingapp.auth.jwt.JwtService;
import com.digitalpartner.bankingapp.auth.repositories.UserRepository;
import com.digitalpartner.bankingapp.entities.Account;
import com.digitalpartner.bankingapp.entities.EAccountType;
import com.digitalpartner.bankingapp.entities.EGender;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.entities.ETransactionType;
import com.digitalpartner.bankingapp.entities.Transactions;
import com.digitalpartner.bankingapp.repositories.AccountRepository;
import com.digitalpartner.bankingapp.repositories.TransactionsRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest(classes = BankappApplication.class)
@ActiveProfiles("securitytest")
class AtmApiTests {

    private static final String KEY = "test-atm-key";
    private static final AtomicInteger SEQUENCE = new AtomicInteger(1);

    @Autowired private WebApplicationContext context;
    @Autowired private AccountRepository accounts;
    @Autowired private TransactionsRepository transactions;
    @Autowired private UserRepository users;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    // --- access ---------------------------------------------------------------

    @Test
    void onlyTheAtmKeyOpensTheAtmEndpoints() throws Exception {
        Account account = newAccount("1000", EStatus.ACTIVE, "XOF");
        String balance = path(account, "balance");

        assertThat(send(get(balance)).getStatus()).isIn(401, 403);
        assertThat(send(get(balance).header(AtmApiKeyFilter.HEADER, "wrong")).getStatus()).isIn(401, 403);
        assertThat(send(get(balance).header(AtmApiKeyFilter.HEADER, "test-internal-key")).getStatus())
                .isIn(401, 403);
        assertThat(send(get(balance).header(InternalApiKeyFilter.HEADER, "test-internal-key")).getStatus())
                .isIn(401, 403);
        assertThat(send(get(balance).header("Authorization", "Bearer " + adminToken())).getStatus())
                .isIn(401, 403);
        assertThat(send(get(balance).header(AtmApiKeyFilter.HEADER, KEY)).getStatus()).isEqualTo(200);
    }

    @Test
    void theAtmKeyOpensNothingElse() throws Exception {
        Account account = newAccount("1000", EStatus.ACTIVE, "XOF");
        for (String path : List.of("/api/v1/accounts", "/api/v1/clients", "/api/v1/auth/me",
                "/api/v1/accounts/by-number/" + account.getAccountNumber(),
                "/api/v1/transactions/" + account.getAccountNumber())) {
            assertThat(send(get(path).header(AtmApiKeyFilter.HEADER, KEY)).getStatus()).as(path).isIn(401, 403);
        }
        assertThat(send(post("/api/v1/transactions/debit").header(AtmApiKeyFilter.HEADER, KEY)
                .contentType(MediaType.APPLICATION_JSON).content("{}")).getStatus()).isIn(401, 403);
    }

    // --- withdrawals ------------------------------------------------------------

    @Test
    void withdrawalDebitsAndIsRecorded() throws Exception {
        Account account = newAccount("50000", EStatus.ACTIVE, "XOF");

        MockHttpServletResponse response = withdraw(account, "20000", UUID.randomUUID());

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Number>read(response.getContentAsString(), "$.balanceAfter").longValue())
                .isEqualTo(30_000);
        assertThat(balance(account)).isEqualByComparingTo("30000");
        List<Transactions> lines = transactions.findByAccount(account);
        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).getTransactionType()).isEqualTo(ETransactionType.WITHDRAWAL);
        assertThat(lines.get(0).getReference())
                .isEqualTo(JsonPath.<String>read(response.getContentAsString(), "$.reference"));
    }

    @Test
    void retryReturnsTheSameReceiptEvenOnceTheAccountIsSuspended() throws Exception {
        Account account = newAccount("20000", EStatus.ACTIVE, "XOF");
        UUID key = UUID.randomUUID();
        String first = withdraw(account, "20000", key).getContentAsString();
        Account suspended = accounts.findById(account.getId()).orElseThrow();
        suspended.setStatus(EStatus.SUSPENDED);
        accounts.save(suspended);

        MockHttpServletResponse retry = withdraw(account, "20000", key);

        assertThat(retry.getStatus()).isEqualTo(200);
        assertThat(JsonPath.<String>read(retry.getContentAsString(), "$.reference"))
                .isEqualTo(JsonPath.<String>read(first, "$.reference"));
        assertThat(balance(account)).isEqualByComparingTo("0");
        assertRefused(withdraw(account, "1000", key), 409, "IDEMPOTENCY_KEY_REUSED");
    }

    @Test
    void parallelRetriesDebitOnce() throws Exception {
        Account account = newAccount("10000", EStatus.ACTIVE, "XOF");
        UUID key = UUID.randomUUID();

        assertThat(inParallel(5, () -> withdraw(account, "2000", key).getStatus())).containsOnly(200);

        assertThat(balance(account)).isEqualByComparingTo("8000");
        assertThat(transactions.findByAccount(account)).hasSize(1);
    }

    @Test
    void parallelWithdrawalsNeverOverdraw() throws Exception {
        Account account = newAccount("5000", EStatus.ACTIVE, "XOF");

        List<Integer> statuses = inParallel(10, () -> withdraw(account, "1000", UUID.randomUUID()).getStatus());

        assertThat(statuses).filteredOn(s -> s == 200).hasSize(5);
        assertThat(statuses).filteredOn(s -> s == 422).hasSize(5);
        assertThat(balance(account)).isEqualByComparingTo("0");
    }

    @Test
    void refusalsCarryACodeAndDebitNothing() throws Exception {
        Account active = newAccount("1000", EStatus.ACTIVE, "XOF");
        Account closed = newAccount("1000", EStatus.CLOSED, "XOF");
        Account euro = newAccount("1000", EStatus.ACTIVE, "EUR");

        assertRefused(withdraw(active, "2000", UUID.randomUUID()), 422, "INSUFFICIENT_FUNDS");
        assertRefused(withdraw(closed, "1000", UUID.randomUUID()), 422, "ACCOUNT_NOT_ACTIVE");
        assertRefused(withdraw(euro, "1000", UUID.randomUUID()), 422, "CURRENCY_NOT_SUPPORTED");
        for (String amount : List.of("-1000", "0", "10.5", "null", "\"abc\"")) {
            assertRefused(withdraw(active, amount, UUID.randomUUID()), 400, "INVALID_REQUEST");
        }
        assertRefused(send(post(path(active, "withdrawals")).header(AtmApiKeyFilter.HEADER, KEY)
                .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":1000}")), 400, "INVALID_REQUEST");
        assertRefused(send(get("/api/v1/atm/accounts/none/balance").header(AtmApiKeyFilter.HEADER, KEY)),
                404, "ACCOUNT_NOT_FOUND");

        assertThat(balance(active)).isEqualByComparingTo("1000");
        assertThat(balance(closed)).isEqualByComparingTo("1000");
        assertThat(balance(euro)).isEqualByComparingTo("1000");
    }

    // --- helpers ------------------------------------------------------------------

    private Account newAccount(String balance, EStatus status, String currency) {
        return accounts.save(Account.builder()
                .accountNumber("ATM-T-" + SEQUENCE.getAndIncrement())
                .balance(new BigDecimal(balance)).status(status).currency(currency)
                .accountType(EAccountType.CURRENT).build());
    }

    private BigDecimal balance(Account account) {
        return accounts.findById(account.getId()).orElseThrow().getBalance();
    }

    private static String path(Account account, String operation) {
        return "/api/v1/atm/accounts/" + account.getAccountNumber() + "/" + operation;
    }

    private MockHttpServletResponse withdraw(Account account, String amount, UUID key) throws Exception {
        return send(post(path(account, "withdrawals"))
                .header(AtmApiKeyFilter.HEADER, KEY)
                .header("Idempotency-Key", key.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":" + amount + "}"));
    }

    private MockHttpServletResponse send(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse();
    }

    private static void assertRefused(MockHttpServletResponse response, int status, String code) throws Exception {
        assertThat(response.getStatus()).isEqualTo(status);
        assertThat(JsonPath.<String>read(response.getContentAsString(), "$.code")).isEqualTo(code);
    }

    private String adminToken() {
        String email = "atm-admin@test.local";
        return jwtService.generateToken(users.findByEmail(email).orElseGet(() -> {
            BankUser user = new BankUser();
            user.setName("ATM test admin");
            user.setEmail(email);
            user.setTelephone("0790000099");
            user.setGender(EGender.MALE);
            user.setPassword(passwordEncoder.encode("irrelevant-password"));
            user.setRole(BankUserRole.ADMIN);
            return users.save(user);
        }));
    }

    private static <T> List<T> inParallel(int times, Callable<T> task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(times);
        try {
            List<Callable<T>> tasks = new ArrayList<>();
            for (int i = 0; i < times; i++) {
                tasks.add(task);
            }
            List<T> results = new ArrayList<>();
            for (Future<T> future : pool.invokeAll(tasks)) {
                results.add(future.get());
            }
            return results;
        } finally {
            pool.shutdown();
        }
    }
}
