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

public class TransactionsRequest {
	
	String transactionType;
	BigDecimal amount;
	String accountNumber;
	String status;

}
