package com.digitalpartner.bankingapp.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountResponse {

    private Long id;

    private String accountNumber;

    private String bankCode;

    private String branchCode;

    private String ribKey;

    private String iban;

    private BigDecimal balance;

    private String currency;

    private String accountType;

    private String status;

    private String fullName;

    private String signatureUrl;

}
