package com.digitalpartner.bankingapp.services.Impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;

import com.digitalpartner.bankingapp.config.TransferFraudProperties;
import com.digitalpartner.bankingapp.dto.FraudResultResponse;
import com.digitalpartner.bankingapp.entities.FraudAccountCheck;
import com.digitalpartner.bankingapp.entities.FraudDecision;
import com.digitalpartner.bankingapp.repositories.FraudAccountCheckRepository;
import com.digitalpartner.bankingapp.repositories.TransactionsRepository;
import com.digitalpartner.bankingapp.services.TransferFraudService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransferFraudServiceImpl implements TransferFraudService {

    private final TransactionsRepository transactionsRepository;
    private final FraudAccountCheckRepository fraudRepo;
    private final TransferFraudProperties properties;

    @Override
    public FraudResultResponse analyzeTransfer(String sourceAccount, String destinationAccount, BigDecimal amount) {
        int riskScore = 0;
        List<String> reasons = new ArrayList<>();
        // 1️⃣ Large transfer check
        if (amount.compareTo(properties.getLargeAmountThreshold()) > 0) {
            riskScore += 50;
            reasons.add("Unusually large transfer amount");
        }
        // 2️⃣ Too many transfers today
        LocalDate today = LocalDate.now();
        int transfersToday = transactionsRepository
                .countTransfersForAccountOnDate(sourceAccount, today);

        if (transfersToday >= properties.getMaxTransfersPerDay()) {
            riskScore += 30;
            reasons.add("Too many transfers today");
        }
        // 3️⃣ Self-transfer check
        if (sourceAccount.equals(destinationAccount)) {
            riskScore += 100;
            reasons.add("Source and destination accounts are the same");
        }
        // 4️⃣ Decide fraud status
        FraudDecision decision;
        if (riskScore >= 80) {
            decision = FraudDecision.FRAUD;
        } else if (riskScore >= 40) {
            decision = FraudDecision.SUSPICIOUS;
        } else {
            decision = FraudDecision.VALID;
        }
        // 5️⃣ Save a log if suspicious/fraudulent
        if (decision != FraudDecision.VALID) {
            saveTransferFraudLog(sourceAccount, riskScore, decision, reasons);
        }

        return new FraudResultResponse(riskScore, decision.name(), reasons);
    }

    private void saveTransferFraudLog(String accountNumber, int riskScore,
                                      FraudDecision decision, List<String> reasons) {
        FraudAccountCheck log = FraudAccountCheck.builder()
                .accountNumberHash(hash(accountNumber))
                .riskScore(riskScore)
                .decision(decision)
                .reasons(String.join(", ", reasons))
                .createdAt(LocalDateTime.now()) // ✅ matches your entity
                .build();
        fraudRepo.save(log);
    }

    private String hash(String value) {
        return DigestUtils.sha256Hex(value);
    }
}


