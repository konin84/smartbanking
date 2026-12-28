package com.digitalpartner;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.digitalpartner.bankingapp.BankappApplication;
import com.digitalpartner.bankingapp.atm.AtmService;
import com.digitalpartner.bankingapp.dto.AccountUpdateRequest;
import com.digitalpartner.bankingapp.dto.CreditDebitRequest;
import com.digitalpartner.bankingapp.dto.TransferRequest;
import com.digitalpartner.bankingapp.entities.Account;
import com.digitalpartner.bankingapp.entities.Client;
import com.digitalpartner.bankingapp.entities.EAccountType;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.repositories.AccountRepository;
import com.digitalpartner.bankingapp.repositories.ClientRepository;
import com.digitalpartner.bankingapp.services.AccountService;
import com.digitalpartner.bankingapp.services.TransactionsService;

/** Simultaneous operations on one account must all count: none may overwrite another's balance. */
@SpringBootTest(classes = BankappApplication.class)
@ActiveProfiles("securitytest")
class AccountLockingTests {

    private static final AtomicInteger SEQUENCE = new AtomicInteger(1);
    private static final BigDecimal THOUSAND = new BigDecimal("1000");

    @Autowired private TransactionsService teller;
    @Autowired private AtmService atm;
    @Autowired private AccountService accountService;
    @Autowired private AccountRepository accounts;
    @Autowired private ClientRepository clients;

    @Test
    void tellerAndAtmOperationsAllCount() throws Exception {
        String account = newAccount("100000");
        String other = newAccount("0");
        List<Callable<Object>> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            tasks.add(() -> teller.debitAccount(new CreditDebitRequest(account, THOUSAND, "debit")));
            tasks.add(() -> teller.creditAccount(new CreditDebitRequest(account, new BigDecimal("3000"), "credit")));
            tasks.add(() -> teller.transfer(new TransferRequest(account, other, THOUSAND, "transfer")));
            tasks.add(() -> atm.withdraw(account, THOUSAND, UUID.randomUUID()));
        }

        runAll(tasks);

        assertThat(balance(account)).isEqualByComparingTo("100000");
        assertThat(balance(other)).isEqualByComparingTo("5000");
    }

    @Test
    void editingAnAccountDoesNotUndoADebit() throws Exception {
        String number = newAccount("100000");
        Long id = accounts.findByAccountNumber(number).orElseThrow().getId();
        List<Callable<Object>> tasks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            AccountUpdateRequest edit = new AccountUpdateRequest();
            edit.setBranchCode("B" + i);
            tasks.add(() -> accountService.updateAccount(id, edit));
            tasks.add(() -> teller.debitAccount(new CreditDebitRequest(number, THOUSAND, "debit")));
        }

        runAll(tasks);

        assertThat(balance(number)).isEqualByComparingTo("90000");
    }

    @Test
    void oppositeTransfersDoNotDeadlock() throws Exception {
        String a = newAccount("50000");
        String b = newAccount("50000");
        List<Callable<Object>> tasks = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            tasks.add(() -> teller.transfer(new TransferRequest(a, b, THOUSAND, "a to b")));
            tasks.add(() -> teller.transfer(new TransferRequest(b, a, new BigDecimal("2000"), "b to a")));
        }

        runAll(tasks);

        assertThat(balance(a)).isEqualByComparingTo("58000");
        assertThat(balance(b)).isEqualByComparingTo("42000");
    }

    private String newAccount(String balance) {
        Client client = clients.save(Client.builder().firstName("Test").lastName("Client").build());
        return accounts.save(Account.builder()
                .accountNumber("LOCK-T-" + SEQUENCE.getAndIncrement())
                .balance(new BigDecimal(balance)).status(EStatus.ACTIVE).currency("XOF")
                .accountType(EAccountType.CURRENT).client(client).build()).getAccountNumber();
    }

    private BigDecimal balance(String accountNumber) {
        return accounts.findByAccountNumber(accountNumber).orElseThrow().getBalance();
    }

    /** Fails if any task fails, a deadlock included. */
    private static void runAll(List<Callable<Object>> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        try {
            for (Future<Object> future : pool.invokeAll(tasks)) {
                future.get();
            }
        } finally {
            pool.shutdown();
        }
    }
}
