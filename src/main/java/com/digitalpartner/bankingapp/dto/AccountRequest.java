package com.digitalpartner.bankingapp.dto;

import com.digitalpartner.bankingapp.entities.EAccountType;

import lombok.Data;

@Data
public class AccountRequest {

    private Long clientId;

//    private String branchCode;

    private String currency;

    private EAccountType accountType;

}