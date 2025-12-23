package com.digitalpartner.services.Impl;

import java.math.BigDecimal;
import java.math.BigInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.digitalpartner.dto.AccountInfo;
import com.digitalpartner.dto.BankResponse;
import com.digitalpartner.dto.ClientRequest;
import com.digitalpartner.dto.CreditDebitRequest;
import com.digitalpartner.dto.EnquiryRequest;
import com.digitalpartner.dto.TransferRequest;
import com.digitalpartner.emailmanagement.dto.EmailDetails;
import com.digitalpartner.emailmanagement.service.EmailService;
import com.digitalpartner.entities.Client;
import com.digitalpartner.repositories.ClientRepository;
import com.digitalpartner.services.ClientService;
import com.digitalpartner.utils.AccountNumberGenerator;
import com.digitalpartner.utils.AccountUtils;

@Service
public class ClientServiceImpl implements ClientService {
	
	@Autowired ClientRepository clientRepository;	
	
	@Autowired EmailService emailService;

	@Override
	public BankResponse createAccount(ClientRequest clientRequest) {
		/**
		- Creating an account -> saving a new client into the database 
		- Check if the user already has an account
		*/
		if( clientRepository.existsByEmail(clientRequest.getEmail())) {
			return BankResponse.builder()
					.responseCode(AccountUtils.CLIENT_EXISTS_CODE)
					.responseMessage(AccountUtils.CLIENT_EXISTS_MESSAGE)
					.accountInfo(null)
 					.build();
		}

		Client newClient =  Client.builder()
				.firstName(clientRequest.getFirstName())
				.lastName(clientRequest.getLastName())
				.otherName(clientRequest.getOtherName())
				.email(clientRequest.getEmail())
				.phoneNumber(clientRequest.getPhoneNumber())
				.alternativePhoneNumber(clientRequest.getAlternativePhoneNumber())
				.gender(clientRequest.getGender())
				.stateOfOrogin(clientRequest.getStateOfOrogin())
				.address(clientRequest.getAddress())
				.accountNumber(AccountNumberGenerator.generate16Digits())
				.accountBalance(BigDecimal.ZERO) // This is to assign 0 at account creation
				.status(clientRequest.getStatus())
				.build();
		
		Client savedClient = clientRepository.save(newClient);
		// System.out.println("Saved client data: " + newClient);
		// System.out.println("ClientRequest = " + clientRequest);
		// Send email alert to client
		EmailDetails emailDetails = EmailDetails.builder()
				.recipient(savedClient.getEmail())
				.subject("Account creatrion")
				.messageBody("Congration, " + "" + savedClient.getFirstName() +" " + savedClient.getLastName() + " "+ savedClient.getOtherName() +
						"\n. Your account has been created successfully!" + " .\n" + "Account Number is: " + savedClient.getAccountNumber())
				.build();
		emailService.sendEmailAlert(emailDetails);
		
		return BankResponse.builder()
				.responseCode(AccountUtils.CLIENT_CREATION_SUCCESS_CODE)
				.responseMessage(AccountUtils.CLIENT_CREATION_SUCCESS_MESSAGE)
				.accountInfo(AccountInfo.builder()
						.accountBalance(newClient.getAccountBalance())
						.accountName(newClient.getFirstName() + " "+ newClient.getLastName() + " " + newClient.getOtherName())
						.accountNumber(newClient.getAccountNumber())
						.build())
				.build();
	}

	@Override
	public BankResponse balanceEnquiry(EnquiryRequest enquiryRequest) {
		//	check if the provided account number exists
		boolean isAccountExist = clientRepository.existsByAccountNumber(enquiryRequest.getAccountNumber());
		if (!isAccountExist){
			return  BankResponse.builder()
					.responseCode(AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_CODE)
					.responseMessage(AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_MESSAGE)
					.accountInfo(null)
					.build();

		}
		// Getting the client with the provided account number
		Client foundClient = clientRepository.findByAccountNumber(enquiryRequest.getAccountNumber());
		
		return BankResponse.builder()
				.responseCode(AccountUtils.BANK_ACCOUNT_EXISTS_CODE)
				.responseMessage(AccountUtils.BANK_ACCOUNT_EXISTS_MESSAGE)
				.accountInfo(AccountInfo.builder()
						.accountBalance(foundClient.getAccountBalance())
						.accountNumber(foundClient.getAccountNumber())
						.accountName(foundClient.getFirstName() +" "+ foundClient.getLastName() + " " + foundClient.getOtherName())
						.build())
				.build();
	}

	@Override
	public String nameEnquiry(EnquiryRequest enquiryRequest) {
		// check if the provided account number exists
		boolean isAccountExist = clientRepository.existsByAccountNumber(enquiryRequest.getAccountNumber());
		if(!isAccountExist) {
		 return	AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_MESSAGE; 
		}
		// Getting the client with the provided account number
		Client foundClient = clientRepository.findByAccountNumber(enquiryRequest.getAccountNumber());
		return foundClient.getFirstName() + " " + foundClient.getLastName() + " " + foundClient.getOtherName();
	}

	@Override
	public BankResponse creditAccount(CreditDebitRequest creditRequest) {
			// check if the provided account number exists
			boolean isAccountExist = clientRepository.existsByAccountNumber(creditRequest.getAccountNumber());
			if (!isAccountExist){
				return  BankResponse.builder()
						.responseCode(AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_CODE)
						.responseMessage(AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_MESSAGE)
						.accountInfo(null)
						.build(); 
			}
			// Getting the client with the provided account number
			Client clientToBeCredited = clientRepository.findByAccountNumber(creditRequest.getAccountNumber());
			clientToBeCredited.setAccountBalance(clientToBeCredited.getAccountBalance().add(creditRequest.getAmount()));
			clientRepository.save(clientToBeCredited);
			
		return BankResponse.builder()
				.responseCode(AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE)
				.responseMessage(AccountUtils.ACCOUNT_CREDITED_SUCCESS_MESSAGE)
				.accountInfo(AccountInfo.builder() 
						.accountName(clientToBeCredited.getFirstName() + " " + clientToBeCredited.getLastName() + " " + clientToBeCredited.getOtherName())
						.accountNumber(clientToBeCredited.getAccountNumber())
						.accountBalance(clientToBeCredited.getAccountBalance())
						.build()) 
				
				.build();
	}

	@Override
	public BankResponse debitAccount(CreditDebitRequest debitRequest) {
		// check if the provided account number exists
			boolean isAccountExist = clientRepository.existsByAccountNumber(debitRequest.getAccountNumber());
			if (!isAccountExist){
				return  BankResponse.builder()
						.responseCode(AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_CODE)
						.responseMessage(AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_MESSAGE)
						.accountInfo(null)
						.build(); 
			}
			// Getting the client with the provided account number
			Client clientToBeDebited = clientRepository.findByAccountNumber(debitRequest.getAccountNumber());
			// clientToBeDebited.getAccountBalance().compareTo(debitRequest.getAmount().equals(clientToBeDebited));
			BigInteger availableBalance = clientToBeDebited.getAccountBalance().toBigInteger();
			BigInteger debitAmount = debitRequest.getAmount().toBigInteger();
			if (availableBalance.intValue() < debitAmount.intValue()) {
				return BankResponse.builder() 
						.responseCode(AccountUtils.INSUFFICIENT_BALANCE_CODE)
						.responseMessage(AccountUtils.INSUFFICIENT_BALANCE_MESSAGE)
						.accountInfo(null)
						.build();
			}
			else {
				clientToBeDebited.setAccountBalance(clientToBeDebited.getAccountBalance().subtract(debitRequest.getAmount()));
				clientRepository.save(clientToBeDebited);
				
				return BankResponse.builder()
						.responseCode(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE)
						.responseMessage(AccountUtils.ACCOUNT_DEBITED_SUCCESS_MESSAGE)
						.accountInfo(AccountInfo.builder()
								.accountName(clientToBeDebited.getFirstName() + " " + clientToBeDebited.getLastName() + " " + clientToBeDebited.getOtherName())
								.accountNumber(clientToBeDebited.getAccountNumber())
								.accountBalance(clientToBeDebited.getAccountBalance())
								.build()) 
						
						.build();
			}
		
	}

	@Override
	public BankResponse transfer(TransferRequest transferRequest) {
		// Get the account to debit (check if it exists)
		boolean isDestinationAccountExist = clientRepository.existsByAccountNumber(transferRequest.getDestinationAccountNumber());

		if (!isDestinationAccountExist){
			return  BankResponse.builder()
					.responseCode(AccountUtils.DESTINATION_ACCOUNT_DOES_NOT_EXIST_CODE)
					.responseMessage(AccountUtils.DESTINATION_ACCOUNT_DOES_NOT_EXIST_MESSAGE)
					.accountInfo(null)
					.build(); 
		} 
       // Get source account number		
		Client sourceAccountNumber  = clientRepository.findByAccountNumber(transferRequest.getSourceAccountNumber());
		
		// Check if the amount I am debiting is not more than the current balance
		if (transferRequest.getAmountToBeTransfered().compareTo(sourceAccountNumber.getAccountBalance()) < 0) {
			return BankResponse.builder() 
					.responseCode(AccountUtils.INSUFFICIENT_BALANCE_CODE)
					.responseMessage(AccountUtils.INSUFFICIENT_BALANCE_MESSAGE)
					.accountInfo(null)
					.build();
		}
		// Debit the amount
		sourceAccountNumber.setAccountBalance(sourceAccountNumber.getAccountBalance().subtract(transferRequest.getAmountToBeTransfered()));
		// Get the amount to credit // Credit it
		clientRepository.save(sourceAccountNumber);
		Client destinationAccountNumber = clientRepository.findByAccountNumber(transferRequest.getDestinationAccountNumber());
		destinationAccountNumber.setAccountBalance(destinationAccountNumber.getAccountBalance().add(transferRequest.getAmountToBeTransfered()));
		
		
		
		
		
		return null;
	}
	
}
