package com.digitalpartner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.digitalpartner.bankingapp.BankappApplication;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.digitalpartner.bankingapp.auth.config.InternalApiKeyFilter;
import com.digitalpartner.bankingapp.auth.entity.BankUser;
import com.digitalpartner.bankingapp.auth.entity.BankUserRole;
import com.digitalpartner.bankingapp.auth.jwt.JwtService;
import com.digitalpartner.bankingapp.auth.repositories.UserRepository;
import com.digitalpartner.bankingapp.entities.EGender;

/**
 * Who can reach what. "Allowed" means anything but 401/403: the handler may
 * still answer 404 or 400 since the test database is empty.
 */
@SpringBootTest(classes = BankappApplication.class)
@ActiveProfiles("securitytest")
class SecurityRulesTests {

    private static final String API_KEY = "test-internal-key";

    private static final String[] DJANGO_LOOKUPS = {
        "/api/v1/accounts/by-number/0000000001",
        "/api/v1/accounts/0000000001/client-signature",
        "/api/v1/clients/by-account-number/0000000001",
        "/api/v1/clients/0000000001/signature",
        "/signatures/anything.png",
    };

    @Autowired private WebApplicationContext context;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private String tokenFor(BankUserRole role) {
        String email = role.name().toLowerCase() + "@test.local";
        BankUser user = userRepository.findByEmail(email).orElseGet(() -> {
            BankUser created = new BankUser();
            created.setName("Test " + role.name());
            created.setEmail(email);
            created.setTelephone("07" + Math.abs(email.hashCode()));
            created.setGender(EGender.MALE);
            created.setPassword(passwordEncoder.encode("irrelevant-password"));
            created.setRole(role);
            return userRepository.save(created);
        });
        return jwtService.generateToken(user);
    }

    private int status(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    private void assertDenied(MockHttpServletRequestBuilder request) throws Exception {
        assertThat(status(request)).isIn(401, 403);
    }

    private void assertAllowed(MockHttpServletRequestBuilder request) throws Exception {
        assertThat(status(request)).isNotIn(401, 403);
    }

    // Each test registers its own address: the tests share one database.
    private MockHttpServletRequestBuilder register(String role, String email, String telephone) {
        return post("/api/v1/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name": "Intruder", "email": "%s", "telephone": "%s",
                 "gender": "MALE", "password": "Intruder-password-1", "role": "%s"}
                """.formatted(email, telephone, role));
    }

    // --- registration -------------------------------------------------------

    @Test
    void anonymousCannotRegisterAnAdmin() throws Exception {
        assertDenied(register("ADMIN", "anonymous@test.local", "0790000001"));
        assertThat(userRepository.findByEmail("anonymous@test.local")).isEmpty();
    }

    @Test
    void nonAdminCannotRegisterAnyone() throws Exception {
        assertDenied(register("BANK_OFFICER", "by-officer@test.local", "0790000002")
            .header("Authorization", "Bearer " + tokenFor(BankUserRole.BANK_OFFICER)));
        assertDenied(register("ADMIN", "by-key@test.local", "0790000003").header(InternalApiKeyFilter.HEADER, API_KEY));
        assertThat(userRepository.findByEmail("by-officer@test.local")).isEmpty();
        assertThat(userRepository.findByEmail("by-key@test.local")).isEmpty();
    }

    @Test
    void adminCanRegister() throws Exception {
        assertAllowed(register("BANK_OFFICER", "by-admin@test.local", "0790000004")
            .header("Authorization", "Bearer " + tokenFor(BankUserRole.ADMIN)));
        assertThat(userRepository.findByEmail("by-admin@test.local")).isPresent();
    }

    @Test
    void loginStaysPublic() throws Exception {
        assertAllowed(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\": \"nobody@test.local\", \"password\": \"wrong\"}"));
    }

    // --- lookups used by chequefraudalert ------------------------------------

    @Test
    void lookupsAreClosedToAnonymous() throws Exception {
        for (String path : DJANGO_LOOKUPS) {
            assertDenied(get(path));
        }
    }

    @Test
    void lookupsRejectAWrongKey() throws Exception {
        for (String path : DJANGO_LOOKUPS) {
            assertDenied(get(path).header(InternalApiKeyFilter.HEADER, "wrong-key"));
        }
    }

    @Test
    void lookupsAcceptTheInternalKeyAndStaff() throws Exception {
        String officer = tokenFor(BankUserRole.BANK_OFFICER);
        for (String path : DJANGO_LOOKUPS) {
            assertAllowed(get(path).header(InternalApiKeyFilter.HEADER, API_KEY));
            assertAllowed(get(path).header("Authorization", "Bearer " + officer));
        }
    }

    @Test
    void lookupsAreClosedToExternalClients() throws Exception {
        String client = tokenFor(BankUserRole.CLIENT_EXTERN);
        for (String path : DJANGO_LOOKUPS) {
            assertDenied(get(path).header("Authorization", "Bearer " + client));
        }
    }

    @Test
    void signatureUploadIsNotOpenedByTheKey() throws Exception {
        assertDenied(post("/api/v1/clients/1/signature").header(InternalApiKeyFilter.HEADER, API_KEY));
    }

    // --- the key reaches nothing else ----------------------------------------

    @Test
    void internalKeyCannotReachOtherEndpoints() throws Exception {
        assertDenied(get("/api/v1/accounts").header(InternalApiKeyFilter.HEADER, API_KEY));
        assertDenied(get("/api/v1/clients").header(InternalApiKeyFilter.HEADER, API_KEY));
        assertDenied(get("/api/v1/transactions").header(InternalApiKeyFilter.HEADER, API_KEY));
        assertDenied(get("/api/v1/auth/me").header(InternalApiKeyFilter.HEADER, API_KEY));
    }

    @Test
    void otherEndpointsStillWorkForStaff() throws Exception {
        assertAllowed(get("/api/v1/accounts").header("Authorization", "Bearer " + tokenFor(BankUserRole.ADMIN)));
    }
}
