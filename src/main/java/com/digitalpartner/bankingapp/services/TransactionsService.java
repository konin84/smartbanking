package com.digitalpartner.bankingapp.services;

import java.time.LocalDate;
import java.util.List;

import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.BankStatementItem;
import com.digitalpartner.bankingapp.dto.CreditDebitRequest;
import com.digitalpartner.bankingapp.dto.TransferRequest;
import com.digitalpartner.bankingapp.entities.Transactions;

public interface TransactionsService {

    BankResponse creditAccount(CreditDebitRequest request);

    BankResponse debitAccount(CreditDebitRequest request);

    BankResponse transfer(TransferRequest request);

    List<Transactions> getTransactionsByAccount(String accountNumber);
    
    
    BankResponse generateAndSendStatement(List<Transactions> transactions, LocalDate start, LocalDate end);
	
    List<Transactions> generateBankStatement(String accountNumber, LocalDate startDate, LocalDate endDate);
    List<BankStatementItem> getBankStatement(String accountNumber);

}