package com.digitalpartner.bankingapp.services.Impl;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import com.digitalpartner.bankingapp.dto.AccountInfo;
import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.ClientRequest;
import com.digitalpartner.bankingapp.dto.CreditDebitRequest;
import com.digitalpartner.bankingapp.dto.EnquiryRequest;
import com.digitalpartner.bankingapp.dto.FraudResultResponse;
import com.digitalpartner.bankingapp.dto.TransactionsRequest;
import com.digitalpartner.bankingapp.dto.TransferRequest;
import com.digitalpartner.bankingapp.emailmanagement.dto.EmailDetails;
import com.digitalpartner.bankingapp.emailmanagement.service.EmailService;
import com.digitalpartner.bankingapp.entities.Client;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.entities.FraudDecision;
import com.digitalpartner.bankingapp.repositories.ClientRepository;
import com.digitalpartner.bankingapp.services.AccountFraudService;
import com.digitalpartner.bankingapp.services.ClientService;
import com.digitalpartner.bankingapp.services.TransactionsService;
import com.digitalpartner.bankingapp.services.TransferFraudService;
import com.digitalpartner.bankingapp.utils.AccountNumberGenerator;
import com.digitalpartner.bankingapp.utils.AccountUtils;

@Service
public class ClientServiceImpl implements ClientService {
	
	@Autowired ClientRepository clientRepository;	
	@Autowired EmailService emailService;
	@Autowired TransactionsService transactionsService;
	@Autowired AccountFraudService accountFraudService;
	@Autowired TransferFraudService transferFraudService;

	
 // ------------------- ACCOUNT CREATION -------------------
    @Override
    public BankResponse createAccount(ClientRequest clientRequest) {
        if (clientRepository.existsByEmail(clientRequest.getEmail())) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.CLIENT_EXISTS_CODE)
                    .responseMessage(AccountUtils.CLIENT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        Client newClient = Client.builder()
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
                .accountBalance(BigDecimal.ZERO)
                .status(clientRequest.getStatus())
                .build();

        Client savedClient = clientRepository.save(newClient);

        // Send email alert
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(savedClient.getEmail())
                .subject("Account creation")
                .messageBody("Congratulations " + getAccountName(savedClient) +
                        "! Your account has been created successfully.\n" +
                        "Account Number: " + savedClient.getAccountNumber())
                .build();
        emailService.sendEmailAlert(emailDetails);

        return BankResponse.builder()
                .responseCode(AccountUtils.CLIENT_CREATION_SUCCESS_CODE)
                .responseMessage(AccountUtils.CLIENT_CREATION_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountNumber(savedClient.getAccountNumber())
                        .accountName(getAccountName(savedClient))
                        .accountBalance(savedClient.getAccountBalance())
                        .build())
                .build();
    }

    // ------------------- BALANCE ENQUIRY -------------------
    @Override
    public BankResponse balanceEnquiry(EnquiryRequest enquiryRequest) {
        return clientRepository.findByAccountNumber(enquiryRequest.getAccountNumber())
                .map(client -> BankResponse.builder()
                        .responseCode(AccountUtils.BANK_ACCOUNT_EXISTS_CODE)
                        .responseMessage(AccountUtils.BANK_ACCOUNT_EXISTS_MESSAGE)
                        .accountInfo(AccountInfo.builder()
                                .accountNumber(client.getAccountNumber())
                                .accountName(getAccountName(client))
                                .accountBalance(client.getAccountBalance())
                                .build())
                        .build())
                .orElseGet(() -> BankResponse.builder()
                        .responseCode(AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_CODE)
                        .responseMessage(AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_MESSAGE)
                        .accountInfo(null)
                        .build());
    }

    // ------------------- DEBIT / CREDIT -------------------
    @Override
    public BankResponse debitAccount(CreditDebitRequest debitRequest) {
        return processTransaction(debitRequest.getAccountNumber(), debitRequest.getAmount(), TransactionType.DEBIT);
    }

    @Override
    public BankResponse creditAccount(CreditDebitRequest creditRequest) {
        return processTransaction(creditRequest.getAccountNumber(), creditRequest.getAmount(), TransactionType.CREDIT);
    }

    // ------------------- TRANSFER -------------------
    @Override
    public BankResponse transfer(TransferRequest transferRequest) {
        String sourceAcc = transferRequest.getSourceAccountNumber();
        String destAcc = transferRequest.getDestinationAccountNumber();
        BigDecimal amount = transferRequest.getAmountToBeTransfered();

        // 1️⃣ Transfer-level fraud check
        FraudResultResponse transferFraud = transferFraudService.analyzeTransfer(sourceAcc, destAcc, amount);
        if (!transferFraud.getDecision().equals(FraudDecision.VALID.name())) {
            if (transferFraud.getDecision().equals(FraudDecision.FRAUD.name())) {
                accountFraudService.logFraudAttempt(sourceAcc, String.join(", ", transferFraud.getReasons()));
            } else {
                accountFraudService.logSuspiciousAttempt(sourceAcc, String.join(", ", transferFraud.getReasons()));
            }
            return BankResponse.builder()
                    .responseCode("TRANSFER_BLOCKED")
                    .responseMessage("Transfer blocked: " + String.join(", ", transferFraud.getReasons()))
                    .accountInfo(null)
                    .build();
        }

        // 2️⃣ Optimistic locking retry
        int retry = 3;
        while (retry > 0) {
            try {
                BankResponse debitResponse = processTransaction(sourceAcc, amount, TransactionType.DEBIT);
                if (!debitResponse.getResponseCode().equals(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE)) {
                    return debitResponse;
                }
                return processTransaction(destAcc, amount, TransactionType.CREDIT);
            } catch (ObjectOptimisticLockingFailureException ex) {
                retry--;
                if (retry == 0) throw ex;
            }
        }

        return BankResponse.builder()
                .responseCode("TRANSFER_FAILED")
                .responseMessage("Transfer failed after multiple attempts")
                .accountInfo(null)
                .build();
    }

    // ------------------- NAME ENQUIRY -------------------
    @Override
    public String nameEnquiry(EnquiryRequest enquiryRequest) {
        return clientRepository.findByAccountNumber(enquiryRequest.getAccountNumber())
                .map(client -> {
                    if (client.getStatus() == EStatus.BLOCKED || client.getStatus() == EStatus.FRAUD) {
                        accountFraudService.logFraudAttempt(client.getAccountNumber(), "Name enquiry on blocked/fraud account");
                        return AccountUtils.ACCOUNT_RESTRICTED_MESSAGE;
                    }
                    accountFraudService.logLegitimateEnquiry(client.getAccountNumber());
                    return getAccountName(client);
                })
                .orElseGet(() -> {
                    accountFraudService.logSuspiciousAttempt(enquiryRequest.getAccountNumber(), "Name enquiry on non-existing account");
                    return AccountUtils.BANK_ACCOUNT_DOES_NOT_EXISTS_MESSAGE;
                });
    }

    // ------------------- HELPER -------------------
    private BankResponse processTransaction(String accountNumber, BigDecimal amount, TransactionType type) {
        Client client = clientRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> {
                    if (type == TransactionType.DEBIT) {
                        accountFraudService.logSuspiciousAttempt(accountNumber, "Attempt to debit non-existent account");
                    }
                    return new RuntimeException("Account not found");
                });

        FraudResultResponse fraudCheck = accountFraudService.analyzeAccount(accountNumber);
        if (!fraudCheck.getDecision().equals(FraudDecision.VALID.name())) {
            if (fraudCheck.getDecision().equals(FraudDecision.FRAUD.name())) {
                accountFraudService.logFraudAttempt(accountNumber, String.join(", ", fraudCheck.getReasons()));
            } else {
                accountFraudService.logSuspiciousAttempt(accountNumber, String.join(", ", fraudCheck.getReasons()));
            }
            return BankResponse.builder()
                    .responseCode("ACCOUNT_SUSPICIOUS")
                    .responseMessage("Transaction blocked: " + String.join(", ", fraudCheck.getReasons()))
                    .accountInfo(null)
                    .build();
        }

        if (type == TransactionType.DEBIT && client.getAccountBalance().compareTo(amount) < 0) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_BALANCE_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        
        if (type == TransactionType.DEBIT) client.setAccountBalance(client.getAccountBalance().subtract(amount));
        else client.setAccountBalance(client.getAccountBalance().add(amount));

        clientRepository.save(client);

        transactionsService.saveTransaction(TransactionsRequest.builder()
                .accountNumber(accountNumber)
                .amount(amount)
                .transactionType(type.name())
                .build());

        return BankResponse.builder()
                .responseCode(type == TransactionType.DEBIT ? AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE : AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE)
                .responseMessage(type == TransactionType.DEBIT ? AccountUtils.ACCOUNT_DEBITED_SUCCESS_MESSAGE : AccountUtils.ACCOUNT_CREDITED_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountNumber(accountNumber)
                        .accountName(getAccountName(client))
                        .accountBalance(client.getAccountBalance())
                        .build())
                .build();
    }

    private String getAccountName(Client client) {
        return client.getFirstName() + " " + client.getLastName() + " " + client.getOtherName();
    }

    private enum TransactionType { DEBIT, CREDIT }
	
}
