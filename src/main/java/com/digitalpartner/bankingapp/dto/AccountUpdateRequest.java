package com.digitalpartner.bankingapp.dto;

import com.digitalpartner.bankingapp.entities.EAccountType;

import lombok.Data;

/**
 * Partial update for an account's identifying/reference fields — for testing
 * purposes (e.g. lining up an account with a specific test cheque). Only
 * non-null fields are applied.
 */
@Data
public class AccountUpdateRequest {

    private String accountNumber;
    private EAccountType accountType;
    private String bankCode;
    private String branchCode;
    private String currency;
    private String iban;
    private String ribKey;
}
