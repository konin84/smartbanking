package com.digitalpartner.bankingapp.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class TransactionStatementDTO {
   LocalDate date;
   String type; // DEBIT / CREDIT
   BigDecimal amount;
   BigDecimal balanceAfterTransaction;
   String status;

}
