package com.digitalpartner.bankingapp.dto;

import com.digitalpartner.bankingapp.entities.EGender;
import com.digitalpartner.bankingapp.entities.EStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class ClientRequest {
	
	String firstName;
	String lastName;
	String otherName;
	EGender gender;
	String address;
	String stateOfOrogin;
//	String accountNumber;  # The account number is auto-generated
	String email;
	String phoneNumber;
	String alternativePhoneNumber;
	EStatus status;
}
