package com.digitalpartner.bankingapp.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransferRequest {
	private String fromAccount;   // Source account
    private String toAccount;     // Destination account
    private BigDecimal amount;    // Amount to transfer
    private String narration;   
}
