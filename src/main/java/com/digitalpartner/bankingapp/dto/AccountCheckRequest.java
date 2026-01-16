package com.digitalpartner.bankingapp.dto;

import lombok.Data;

@Data
public class AccountCheckRequest {
	 private String accountNumber;
	 private String bankCode;
	 private String country;
}
