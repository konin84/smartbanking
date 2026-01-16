package com.digitalpartner.bankingapp.services.Impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.digitalpartner.bankingapp.dto.FraudResultResponse;
import com.digitalpartner.bankingapp.entities.Client;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.entities.FraudAccountCheck;
import com.digitalpartner.bankingapp.entities.FraudDecision;
import com.digitalpartner.bankingapp.repositories.ClientRepository;
import com.digitalpartner.bankingapp.repositories.FraudAccountCheckRepository;
import com.digitalpartner.bankingapp.services.AccountFraudService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountFraudServiceImpl implements AccountFraudService{
	
	@Autowired ClientRepository clientRepository;
	@Autowired FraudAccountCheckRepository fraudRepo;
	

	@Override
    public FraudResultResponse analyzeAccount(String accountNumber) {

        int riskScore = 0;
        List<String> reasons = new ArrayList<>();

        Optional<Client> clientOpt =
                clientRepository.findByAccountNumber(accountNumber);

        if (clientOpt.isEmpty()) {
            riskScore += 60;
            reasons.add("Account number does not exist");
        } else {
            Client client = clientOpt.get();

            if (client.getStatus() == EStatus.BLOCKED) {
                riskScore += 80;
                reasons.add("Account is blocked");
            }

            long daysOld = ChronoUnit.DAYS.between(
                    client.getCreatedAt(), LocalDateTime.now());

            if (daysOld < 7) {
                riskScore += 20;
                reasons.add("Newly created account");
            }
        }

        FraudDecision decision = decide(riskScore);
        saveLog(accountNumber, riskScore, decision, reasons);

        return new FraudResultResponse(riskScore, decision.name(), reasons);
    }

    @Override
    public void logEnquiry(String accountNumber, String reason) {
        saveLog(accountNumber, 10, FraudDecision.SUSPICIOUS, reason);
    }

    private FraudDecision decide(int score) {
        if (score >= 80) return FraudDecision.FRAUD;
        if (score >= 50) return FraudDecision.SUSPICIOUS;
        return FraudDecision.VALID;
    }

    public void saveLog(String accountNumber,  int score, FraudDecision decision,  List<String> reasons) 
    { 
        FraudAccountCheck log = new FraudAccountCheck();
        log.setAccountNumberHash(hash(accountNumber));
        log.setRiskScore(score);
        log.setDecision(decision);
        log.setReasons(String.join(", ", reasons));

        fraudRepo.save(log);
    }

    private void saveLog(String accountNumber,  int score,  FraudDecision decision, String reason) {
        saveLog(accountNumber, score, decision, List.of(reason));
    }

    private String hash(String value) {
        return DigestUtils.sha256Hex(value);
    }

	@Override
	public void logSuspiciousAttempt(String accountNumber, String reason) {
		saveLog(accountNumber, 50, FraudDecision.SUSPICIOUS, reason);
		
	}

	@Override
	public void logFraudAttempt(String accountNumber, String reason) {
		saveLog(accountNumber, 90, FraudDecision.FRAUD, reason);
		
	}

	@Override
	public void logLegitimateEnquiry(String accountNumber) {
		saveLog(accountNumber, 0, FraudDecision.VALID, "Legitimate enquiry");
		
	}

	@Override
	public long recentAttempts(String accountNumber, int minutes) {
		return fraudRepo.countByAccountNumberHashAndCreatedAtAfter(
	            hash(accountNumber),
	            LocalDateTime.now().minusMinutes(minutes)
	    );
	}

	@Override
	public FraudResultResponse analyzeTransferAdvanced(Client source, String destinationAccount, BigDecimal amount) {
		int riskScore = 0;
	    List<String> reasons = new ArrayList<>();

	    // Velocity rule
	    long recent5Min = recentAttempts(source.getAccountNumber(), 5);
	    if (recent5Min >= 5) {
	        riskScore += 40;
	        reasons.add("Too many transfers in short time");
	    }

	    long recent10Min = recentAttempts(source.getAccountNumber(), 10);
	    if (recent10Min >= 10) {
	        riskScore += 70;
	        reasons.add("Excessive transfer activity");
	    }

	    // Balance drain rule
	    BigDecimal ratio =
	            amount.divide(source.getAccountBalance(), 2, RoundingMode.HALF_UP);

	    if (ratio.compareTo(new BigDecimal("0.9")) >= 0) {
	        riskScore += 80;
	        reasons.add("Attempt to drain account balance");
	    } else if (ratio.compareTo(new BigDecimal("0.7")) >= 0) {
	        riskScore += 40;
	        reasons.add("Large percentage of balance transferred");
	    }

	    FraudDecision decision = decide(riskScore);
	    saveLog(source.getAccountNumber(), riskScore, decision, reasons);

	    return new FraudResultResponse(riskScore, decision.name(), reasons);
	}
		
		
}
