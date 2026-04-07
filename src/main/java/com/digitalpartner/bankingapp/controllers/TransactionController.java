package com.digitalpartner.bankingapp.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.BankStatementItem;
import com.digitalpartner.bankingapp.dto.CreditDebitRequest;
import com.digitalpartner.bankingapp.dto.TransferRequest;
import com.digitalpartner.bankingapp.entities.Transactions;
import com.digitalpartner.bankingapp.services.TransactionsService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/transactions")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
@Tag(name = "TRANSACTION MANAGEMENT", description = "APIs for managing client bank's transactions")

public class TransactionController {

    private final TransactionsService transactionService;

    @PostMapping("/credit")
    public ResponseEntity<BankResponse> credit(@RequestBody CreditDebitRequest request) {
        return ResponseEntity.ok(transactionService.creditAccount(request));
    }

    @PostMapping("/debit")
    public ResponseEntity<BankResponse> debit(@RequestBody CreditDebitRequest request) {
        return ResponseEntity.ok(transactionService.debitAccount(request));
    }

    @PostMapping("/transfer")
    public ResponseEntity<BankResponse> transfer(@RequestBody TransferRequest request) {
        return ResponseEntity.ok(transactionService.transfer(request));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<List<Transactions>> getTransactions(@PathVariable String accountNumber) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountNumber));
    }
    
    
 // --- GET BANK STATEMENT (JSON) ---
    @GetMapping("/statement/{accountNumber}")
    public ResponseEntity<List<BankStatementItem>> getBankStatement(
            @PathVariable String accountNumber,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusMonths(1);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();

        List<Transactions> transactions = transactionService.generateBankStatement(accountNumber, start, end);

        List<BankStatementItem> statement = transactions.stream().map(tx -> BankStatementItem.builder()
                .reference(tx.getReference())
                .type(tx.getTransactionType().name())
                .amount(tx.getAmount())
                .description(tx.getDescription())
                .transactionDate(tx.getTransactionDate())
                .status(tx.getStatus().name())
                .build()
        ).toList();

        return ResponseEntity.ok(statement);
    }

    // --- GENERATE PDF & SEND VIA EMAIL ---
    @PostMapping("/statement/send/{accountNumber}")
    public ResponseEntity<BankResponse> generateAndSendStatement(
            @PathVariable String accountNumber,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusMonths(1);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();

        List<Transactions> transactions = transactionService.generateBankStatement(accountNumber, start, end);

        BankResponse response = transactionService.generateAndSendStatement(transactions, start, end);
        return ResponseEntity.ok(response);
    }
    
}