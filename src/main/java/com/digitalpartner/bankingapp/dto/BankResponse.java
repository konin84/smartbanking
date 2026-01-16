package com.digitalpartner.bankingapp.dto;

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
public class BankResponse {

	String responseCode;
	String responseMessage;
	AccountInfo accountInfo;
}
