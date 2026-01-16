package com.digitalpartner.bankingapp.dto;

import java.math.BigDecimal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level=AccessLevel.PRIVATE)

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountInfo {
	String accountName;
	BigDecimal accountBalance;
	String accountNumber;
	

}
