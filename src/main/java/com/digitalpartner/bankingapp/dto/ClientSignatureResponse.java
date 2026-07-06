package com.digitalpartner.bankingapp.dto;

import lombok.Builder;

@Builder
public class ClientSignatureResponse {

    private String fullName;
    private String signatureUrl;
    private String accountNumber;

    public ClientSignatureResponse(String fullName, String signatureUrl, String accountNumber) {
        this.fullName = fullName;
        this.signatureUrl = signatureUrl;
        this.accountNumber = accountNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public String getSignatureUrl() {
        return signatureUrl;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}