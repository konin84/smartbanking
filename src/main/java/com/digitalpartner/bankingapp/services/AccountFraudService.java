package com.digitalpartner.bankingapp.services;

import java.math.BigDecimal;
import java.util.List;

import com.digitalpartner.bankingapp.dto.FraudResultResponse;
import com.digitalpartner.bankingapp.entities.Client;
import com.digitalpartner.bankingapp.entities.FraudDecision;

public interface AccountFraudService {
	FraudResultResponse analyzeAccount(String accountNumber);
    void logEnquiry(String accountNumber, String reason);
    void logSuspiciousAttempt(String accountNumber, String reason);
    void logFraudAttempt(String accountNumber, String reason);
    void logLegitimateEnquiry(String accountNumber);
    void saveLog(String accountNumber, int score,  FraudDecision decision, List<String> reasons);
    long recentAttempts(String accountNumber, int minutes);
    FraudResultResponse analyzeTransferAdvanced(Client source, String destinationAccount, BigDecimal amount);
}
