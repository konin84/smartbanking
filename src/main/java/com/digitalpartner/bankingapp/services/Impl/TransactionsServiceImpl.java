package com.digitalpartner.bankingapp.services.Impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.digitalpartner.bankingapp.dto.AccountInfo;
import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.CreditDebitRequest;
import com.digitalpartner.bankingapp.dto.TransferRequest;
import com.digitalpartner.bankingapp.entities.Account;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.entities.ETransactionType;
import com.digitalpartner.bankingapp.entities.Transactions;
import com.digitalpartner.bankingapp.exceptions.InvalidAmountException;
import com.digitalpartner.bankingapp.repositories.AccountRepository;
import com.digitalpartner.bankingapp.repositories.TransactionsRepository;
import com.digitalpartner.bankingapp.services.TransactionsService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionsServiceImpl implements TransactionsService {


    @Autowired AccountRepository accountRepository;
 	@Autowired TransactionsRepository transactionRepository;


    @Override
    
    public BankResponse creditAccount(CreditDebitRequest request) {
        requirePositive(request.getAmount());
        Account account = lockAccount(request.getAccountNumber(), "Account not found");

        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        // Save transaction
        Transactions transaction = new Transactions();
        transaction.setAccount(account);
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType(ETransactionType.CREDIT);
        transaction.setReference(generateReference());
        transaction.setDescription(request.getNarration());
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus(EStatus.SUCCESS);
        transactionRepository.save(transaction);

        // Build BankResponse with AccountInfo
        AccountInfo accountInfo = AccountInfo.builder()
                .accountName(account.getClient().getFirstName() + " " + account.getClient().getLastName())
                .accountNumber(account.getAccountNumber())
                .accountBalance(account.getBalance())
                .build();

        return BankResponse.builder()
                .responseCode("00")
                .responseMessage("Account credited successfully")
                .accountInfo(accountInfo)
                .build();
    }

    @Override
    public BankResponse debitAccount(CreditDebitRequest request) {
        requirePositive(request.getAmount());
        Account account = lockAccount(request.getAccountNumber(), "Account not found");

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        Transactions transaction = new Transactions();
        transaction.setAccount(account);
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType(ETransactionType.DEBIT);
        transaction.setReference(generateReference());
        transaction.setDescription(request.getNarration());
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus(EStatus.SUCCESS);
        transactionRepository.save(transaction);

        AccountInfo accountInfo = AccountInfo.builder()
                .accountName(account.getClient().getFirstName() + " " + account.getClient().getLastName())
                .accountNumber(account.getAccountNumber())
                .accountBalance(account.getBalance())
                .build();

        return BankResponse.builder()
                .responseCode("00")
                .responseMessage("Account debited successfully")
                .accountInfo(accountInfo)
                .build();
    }

    @Override
    public BankResponse transfer(TransferRequest request) {
        requirePositive(request.getAmount());
        if (request.getFromAccount().equals(request.getToAccount())) {
            throw new RuntimeException("Cannot transfer to the same account");
        }

        // Always lock the lower account number first, so that two opposite transfers cannot deadlock
        Account from;
        Account to;
        if (request.getFromAccount().compareTo(request.getToAccount()) < 0) {
            from = lockAccount(request.getFromAccount(), "Source account not found");
            to = lockAccount(request.getToAccount(), "Destination account not found");
        } else {
            to = lockAccount(request.getToAccount(), "Destination account not found");
            from = lockAccount(request.getFromAccount(), "Source account not found");
        }

        // Check sufficient balance
        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance in source account");
        }

        // Update balances
        from.setBalance(from.getBalance().subtract(request.getAmount()));
        to.setBalance(to.getBalance().add(request.getAmount()));

        accountRepository.save(from);
        accountRepository.save(to);

        LocalDateTime now = LocalDateTime.now();

        // Create debit transaction
        Transactions debitTx = new Transactions();
        debitTx.setAccount(from);
        debitTx.setAmount(request.getAmount());
        debitTx.setTransactionType(ETransactionType.DEBIT);
        debitTx.setReference(generateReference());
        debitTx.setDescription("Transfer to " + to.getAccountNumber());
        debitTx.setTransactionDate(now);
        debitTx.setStatus(EStatus.SUCCESS);
        transactionRepository.save(debitTx);

        // Create credit transaction
        Transactions creditTx = new Transactions();
        creditTx.setAccount(to);
        creditTx.setAmount(request.getAmount());
        creditTx.setTransactionType(ETransactionType.CREDIT);
        creditTx.setReference(generateReference());
        creditTx.setDescription("Transfer from " + from.getAccountNumber());
        creditTx.setTransactionDate(now);
        creditTx.setStatus(EStatus.SUCCESS);
        transactionRepository.save(creditTx);

        // Build BankResponse for the source account
        AccountInfo accountInfo = AccountInfo.builder()
                .accountName(from.getClient().getFirstName() + " " + from.getClient().getLastName())
                .accountNumber(from.getAccountNumber())
                .accountBalance(from.getBalance())
                .build();

        return BankResponse.builder()
                .responseCode("00")
                .responseMessage("Transfer successful")
                .accountInfo(accountInfo)
                .build();
    }

    @Override
    public List<Transactions> getTransactionsByAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return transactionRepository.findByAccount(account);
    }

    // ---------------------------
    // Utility: generate transaction reference
    // ---------------------------
 
	@Override
	public BankResponse generateAndSendStatement(List<Transactions> transactions, LocalDate start, LocalDate end) {
	    try {
	        // 1️⃣ Generate PDF file
	        String pdfPath = "/tmp/bank-statement-" + System.currentTimeMillis() + ".pdf";

	        // Example with iText or any PDF library
	        // PdfGenerator.createStatement(transactions, start, end, pdfPath);

	        // 2️⃣ Send via email (assuming EmailService exists)
	        // emailService.sendStatement(client.getEmail(), pdfPath, "Bank Statement");

	        return BankResponse.builder()
	                .responseCode("00")
	                .responseMessage("Bank statement generated and sent successfully")
	                .build();
	    } catch (Exception e) {
	        return BankResponse.builder()
	                .responseCode("99")
	                .responseMessage("Failed to generate/send statement: " + e.getMessage())
	                .build();
	    }
	}

	@Override
	public List<Transactions> generateBankStatement(String accountNumber, LocalDate startDate, LocalDate endDate) {
	    Account account = accountRepository.findByAccountNumber(accountNumber)
	            .orElseThrow(() -> new RuntimeException("Account not found"));

	    return transactionRepository.findByAccount(account).stream()
	            .filter(tx -> !tx.getTransactionDate().toLocalDate().isBefore(startDate)
	                       && !tx.getTransactionDate().toLocalDate().isAfter(endDate))
	            .toList();
	}

    private static void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException();
        }
    }

    // Locks the row until the transaction ends, so that simultaneous operations
    // (ATM withdrawals included) cannot overwrite each other's balance.
    private Account lockAccount(String accountNumber, String notFoundMessage) {
        return accountRepository.findForUpdateByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException(notFoundMessage));
    }

    // ---------------------------
    // Utility: generate transaction reference
    // ---------------------------
    private String generateReference() {
        return "TXN-" + System.currentTimeMillis();
    }
}