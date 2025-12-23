package com.digitalpartner.dto;

import com.digitalpartner.entities.EGender;
import com.digitalpartner.entities.EStatus;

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
