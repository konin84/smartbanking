package com.digitalpartner.bankingapp.services;

import java.time.LocalDate;
import java.util.List;

import com.digitalpartner.bankingapp.dto.TransactionsRequest;
import com.digitalpartner.bankingapp.entities.Transactions;

public interface TransactionsService {
 void saveTransaction(TransactionsRequest transactionRequest);
 List<Transactions> getTransactionsForAccount(String accountNumber, LocalDate startDate, LocalDate endDate);

}
