package com.digitalpartner;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import com.digitalpartner.bankingapp.BankappApplication;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = BankappApplication.class)
@ActiveProfiles("securitytest")
class BankappApplicationTests {

	@Test
	void contextLoads() {
	}

}
