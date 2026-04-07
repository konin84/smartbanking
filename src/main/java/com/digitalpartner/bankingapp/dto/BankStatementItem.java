package com.digitalpartner.bankingapp.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BankStatementItem {

    private String reference;
    private String type; // CREDIT or DEBIT
    private BigDecimal amount;
    private String description;
    private LocalDateTime transactionDate;
    private String status;
}