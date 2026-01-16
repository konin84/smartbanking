package com.digitalpartner.bankingapp.services.Impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.digitalpartner.bankingapp.dto.TransactionsRequest;
import com.digitalpartner.bankingapp.entities.Transactions;
import com.digitalpartner.bankingapp.repositories.TransactionsRepository;
import com.digitalpartner.bankingapp.services.TransactionsService;

@Service
public class TransactionsImp implements TransactionsService{

	@Autowired TransactionsRepository transactionsRepository;
	
	@Override
	public void saveTransaction(TransactionsRequest transactionRequest) {

		Transactions t = Transactions.builder()
                .accountNumber(transactionRequest.getAccountNumber())
                .amount(transactionRequest.getAmount())
                .transactionType(transactionRequest.getTransactionType())
                .status("SUCCESS") // you can adjust based on rules
                .createdAt(LocalDate.now())
                .modifiedAt(LocalDate.now())
                .build();
        transactionsRepository.save(t);
		
	}

	@Override
	public List<Transactions> getTransactionsForAccount(String accountNumber, LocalDate startDate, LocalDate endDate) {
		 List<Transactions> transactions = transactionsRepository.findByAccountNumberAndCreatedAtBetween(accountNumber, startDate, endDate);
		    return transactions != null ? transactions : new ArrayList<>();

	}

}
