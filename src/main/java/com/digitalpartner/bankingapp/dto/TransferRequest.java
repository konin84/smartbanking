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
	String sourceAccountNumber;
	String destinationAccountNumber;
	BigDecimal amountToBeTransfered;
}
