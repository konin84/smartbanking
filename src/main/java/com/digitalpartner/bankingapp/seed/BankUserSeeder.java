package com.digitalpartner.bankingapp.seed;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.digitalpartner.bankingapp.auth.entity.BankUser;
import com.digitalpartner.bankingapp.auth.entity.BankUserRole;
import com.digitalpartner.bankingapp.auth.repositories.UserRepository;
import com.digitalpartner.bankingapp.entities.EGender;

import lombok.extern.slf4j.Slf4j;

/**
 * Seeds one BankUser per essential role on every startup. Idempotent —
 * skips any account whose email already exists, so it's safe to run on
 * every deploy (mirrors chequefraudalert's seed_users management command).
 *
 * The password comes from seed.default-password (env SEED_DEFAULT_PASSWORD).
 * It used to be hard-coded here, in a public repo. Without it, nothing is
 * seeded.
 */
@Component
@Slf4j
public class BankUserSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String defaultPassword;

    public BankUserSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${seed.default-password:}") String defaultPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultPassword = defaultPassword;
    }

    private record SeedUser(String name, String email, String telephone, BankUserRole role) {
    }

    private static final SeedUser[] SEED_USERS = {
            new SeedUser("Bank Admin", "adminbank@yopmail.com", "0100000001", BankUserRole.ADMIN),
            new SeedUser("Bank Officer", "bankofficer@yopmail.com", "0100000002", BankUserRole.BANK_OFFICER),
    };

    @Override
    public void run(String... args) {
        if (defaultPassword.isBlank()) {
            log.info("SEED_DEFAULT_PASSWORD not set — no seed users created");
            return;
        }
        for (SeedUser seed : SEED_USERS) {
            if (userRepository.existsByEmail(seed.email())) {
                log.info("Seed user already exists, skipping: {}", seed.email());
                continue;
            }

            BankUser user = new BankUser();
            user.setName(seed.name());
            user.setEmail(seed.email());
            user.setTelephone(seed.telephone());
            user.setGender(EGender.MALE);
            user.setPassword(passwordEncoder.encode(defaultPassword));
            user.setRole(seed.role());

            userRepository.save(user);
            log.info("Created seed user: {} ({})", seed.email(), seed.role());
        }
    }
}
