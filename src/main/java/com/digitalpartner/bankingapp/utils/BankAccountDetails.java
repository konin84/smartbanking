package com.digitalpartner.bankingapp.utils;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BankAccountDetails {

    private String bankCode;
    private String branchCode;
    private String accountNumber;
    private String ribKey;
    private String iban;
}