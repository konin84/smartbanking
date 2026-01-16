package com.digitalpartner.bankingapp.services;

import java.math.BigDecimal;

import com.digitalpartner.bankingapp.dto.FraudResultResponse;

public interface TransferFraudService {
	FraudResultResponse analyzeTransfer(
            String sourceAccount,
            String destinationAccount,
            BigDecimal amount
    );
}
