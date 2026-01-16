package com.digitalpartner.bankingapp.controllers;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.digitalpartner.bankingapp.dto.FraudResultResponse;
import com.digitalpartner.bankingapp.services.AccountFraudService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
@CrossOrigin(origins = "*", maxAge = 19000)

@RestController
@RequestMapping("/api/v1/fraud/accounts")
@RequiredArgsConstructor
@Tag(name="FRAUD DETECTION APIs MANAGEMENT")
public class AccountFraudController {
	
	private final AccountFraudService fraudService;  // I could also use Autowired

    @PostMapping("/accounts/{accountNumber}/fraud-check")
    public FraudResultResponse check(@PathVariable String accountNumber) {
        return fraudService.analyzeAccount(accountNumber);
    }

}
