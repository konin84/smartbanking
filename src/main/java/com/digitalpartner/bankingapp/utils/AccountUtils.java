package com.digitalpartner.bankingapp.utils;

import java.time.Year;

public class AccountUtils {
	
	public static final String ACCOUNT_EXISTS_CODE = "001";
	public static final String ACCOUNT_EXISTS_MESSAGE = "This user already has an account created!";
	
	public static final String ACCOUNT_CREATION_SUCCESS_CODE = "002";
	public static final String ACCOUNT_CREATION_SUCCESS_MESSAGE = "User created successfully!";
	
	public static final String ACCOUNT_DOES_NOT_EXIST_CODE = "003";
	public static final String ACCOUNT_DOES_NOT_EXIST_MESSAGE = "The user with the provided account does not exist!";
	
	public static final String ACCOUNT_FOUND_CODE = "004";
	public static final String ACCOUNT_NOT_FOUND_MESSAGE = "The account is found";
	
	public static final String ACCOUNT_CREDITED_SUCCESS_CODE = "005";
	public static final String ACCOUNT_CREDITED_SUCCESS_MESSAGE = "The account has been credited successfully!";

	public static final String ACCOUNT_DEBITED_SUCCESS_CODE = "007";
	public static final String ACCOUNT_DEBITED_SUCCESS_MESSAGE = "The account has been debited successfully!";

	public static final String DESTINATION_ACCOUNT_DOES_NOT_EXIST_CODE = "008";
	public static final String DESTINATION_ACCOUNT_DOES_NOT_EXIST_MESSAGE = "The destination account number provided account does not exist!";
	
	public static final String SUCCESSFUL_TRANSFER_CODE = "009";
	public static final String SUCCESSFUL_TRANSFER_MESSAGE = "The transfer was successful!";
	
	public static final String LOGIN_SUCCESS_CODE = "010";
	public static final String LOGIN_SUCCESS_MESSAGE = "Successfully logged in!";
	
	public static final String ACCOUNT_UPDATE_SUCCESS_CODE = "011";
	public static final String ACCOUNT_UPDATE_SUCCESS_MESSAGE = "User details updated successfully!";

	public static final String REFRESHTOKEN_SUCCESS_CODE = "012";
	public static final String REFRESHTOKEN_SUCCESS_MESSAGE = "Sucessfull!";
	
	public static final String CLIENT_EXISTS_CODE = "013";
	public static final String CLIENT_EXISTS_MESSAGE = "This client already has an account created!";
	
	public static final String CLIENT_CREATION_SUCCESS_CODE = "014";
	public static final String CLIENT_CREATION_SUCCESS_MESSAGE = "Client created successfully!";
	
	public static final String BANK_ACCOUNT_DOES_NOT_EXISTS_CODE = "015";
	public static final String BANK_ACCOUNT_DOES_NOT_EXISTS_MESSAGE = "The account number entered does not exist!";
	
	public static final String BANK_ACCOUNT_EXISTS_CODE = "016";
	public static final String BANK_ACCOUNT_EXISTS_MESSAGE = "The account found successfullyS!";
	
	public static final String INSUFFICIENT_BALANCE_CODE = "017";
	public static final String INSUFFICIENT_BALANCE_MESSAGE = "This account does not have sufficient amount!";
	public static final String ACCOUNT_RESTRICTED_MESSAGE = "This account is restricted";
	
	public static final String SOURCE_ACCOUNT_DOES_NOT_EXIST_CODE = "078";
	public static final String SOURCE_ACCOUNT_DOES_NOT_EXIST_MESSAGE = "The source account number provided account does not exist!";
	
	
	public static String generateAccountNumber() {
		// year + randomSixDigits	
		Year  currentYear = Year.now();
		int min = 1000000;
		int max = 99999999;	
		// Generate a random number between min and max
		int randomNum  =  (int) Math.floor(Math.random() * (max - min + 1) + min);	
		// convert the current year and the randomNumber to string and concatenate them
		String year = String.valueOf(currentYear);
		String randomNumber = String.valueOf(randomNum);		
		StringBuilder accountNumber = new StringBuilder();		
		return accountNumber.append(year).append(randomNumber).toString();
		// return "BA0-" + accountNumber.append(year).append(randomNumber).toString();

	}
	
	
	public enum UserRole {
	    USER,
	    ADMIN,
	    DOCTOR,
	    CASHIER,
	    ACCOUNTANT,
	    
	}

	
}
