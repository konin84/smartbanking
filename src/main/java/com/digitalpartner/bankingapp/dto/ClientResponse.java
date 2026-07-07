package com.digitalpartner.bankingapp.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientResponse {

    private Long id;

    private String firstName;
    private String lastName;
    private String otherName;
    private String gender;

    private String email;
    private String phoneNumber;

    private String accountNumber;
    private BigDecimal accountBalance;
    private String bankCode;
    private String branchCode;
    private String ribKey;
    private String iban;
    private String currency;

    private String status;
    private String kycStatus;

    // Signature
    private String signatureUrl;
    private LocalDateTime signatureUploadedAt;
}