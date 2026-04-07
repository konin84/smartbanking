package com.digitalpartner.bankingapp.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreditDebitRequest {
	   private String accountNumber;   // Target account
	   private BigDecimal amount;      // Amount to credit or debit
	   private String narration;       // Optional description

}
