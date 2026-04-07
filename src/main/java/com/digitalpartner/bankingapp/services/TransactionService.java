package com.digitalpartner.bankingapp.services;

import java.time.LocalDate;
import java.util.List;

import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.BankStatementItem;
import com.digitalpartner.bankingapp.entities.Transactions;

public interface TransactionService {

 /**
  * Generate PDF for the given transactions, save it, and send to the client via email.
  * @return BankResponse indicating success/failure
  */
 BankResponse generateAndSendStatement(List<Transactions> transactions, LocalDate start, LocalDate end);
	
 List<Transactions> generateBankStatement(String accountNumber, LocalDate startDate, LocalDate endDate);
 List<BankStatementItem> getBankStatement(String accountNumber);

}
