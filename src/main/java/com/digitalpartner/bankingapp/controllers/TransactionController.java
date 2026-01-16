package com.digitalpartner.bankingapp.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digitalpartner.bankingapp.dto.TransactionStatementDTO;
import com.digitalpartner.bankingapp.entities.Transactions;
import com.digitalpartner.bankingapp.services.BankStatment;

import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin(origins = "*", maxAge = 19000)
@RestController
@RequestMapping("/api/v1/transactions/")
@Tag(name="CLIENT TRANSACTIONS APIs MANAGEMENT")

public class TransactionController {

    @Autowired
    private BankStatment bankStatment;

    // 🔹 Fetch transactions for a period
    @GetMapping("/statement")
    public ResponseEntity<List<Transactions>> getStatement(
            @RequestParam String accountNumber,
            @RequestParam String startDate,
            @RequestParam String endDate) {
    	  
    	LocalDate start = LocalDate.parse(startDate); // convert string to LocalDate
        LocalDate end = LocalDate.parse(endDate);

        List<Transactions> transactions =
                bankStatment.generateBankStatement(accountNumber, start, end);

        return ResponseEntity.ok(transactions);
    }

    
    @GetMapping("/{accountNumber}/statement")
    public ResponseEntity<List<TransactionStatementDTO>> getBankStatement(
            @PathVariable String accountNumber,
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<TransactionStatementDTO> statement = bankStatment.generateClientBankStatement(accountNumber, startDate, endDate);

        if (statement.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(statement);
    }
    
    
    // 🔹 Generate PDF + send email
    @PostMapping("/statement/generate")
    public ResponseEntity<String> generateAndSendStatement(
            @RequestParam String accountNumber,
            @RequestParam String startDate,
            @RequestParam String endDate) {

    	LocalDate start = LocalDate.parse(startDate); // convert string to LocalDate
        LocalDate end = LocalDate.parse(endDate);
        List<Transactions> transactions =
                bankStatment.generateBankStatement(accountNumber, start, end);

        if (transactions.isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body("No transactions found for the given period");
        }

        bankStatment.generateAndSendStatement(transactions, start, end);

        return ResponseEntity.ok("Bank statement generated and sent successfully");
    }
}
