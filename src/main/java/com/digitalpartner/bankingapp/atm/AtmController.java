package com.digitalpartner.bankingapp.atm;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.digitalpartner.bankingapp.atm.AtmDtos.BalanceResponse;
import com.digitalpartner.bankingapp.atm.AtmDtos.ErrorResponse;
import com.digitalpartner.bankingapp.atm.AtmDtos.WithdrawalRequest;
import com.digitalpartner.bankingapp.atm.AtmDtos.WithdrawalResponse;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Called by atm-demo only, never by a person: see AtmApiKeyFilter. */
@RestController
@RequestMapping("/api/v1/atm/accounts/{accountNumber}")
@RequiredArgsConstructor
@Tag(name = "ATM", description = "Balance and withdrawals for the ATM (X-Atm-Api-Key)")
public class AtmController {

    private final AtmService service;

    @GetMapping("/balance")
    public BalanceResponse balance(@PathVariable String accountNumber) {
        return service.balance(accountNumber);
    }

    @PostMapping("/withdrawals")
    public WithdrawalResponse withdraw(
            @PathVariable String accountNumber,
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @Valid @RequestBody WithdrawalRequest request) {
        return service.withdraw(accountNumber, request.amount(), idempotencyKey);
    }

    // Handled here because GlobalExceptionHandler would turn these into a 500,
    // which the ATM has to read as "maybe debited".

    @ExceptionHandler(AtmRefusedException.class)
    ResponseEntity<ErrorResponse> handleRefused(AtmRefusedException ex) {
        return ResponseEntity.status(ex.getStatus()).body(new ErrorResponse(ex.getCode(), ex.getMessage()));
    }

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        MissingRequestHeaderException.class,
        MethodArgumentTypeMismatchException.class,
        HttpMessageNotReadableException.class
    })
    ResponseEntity<ErrorResponse> handleInvalid(Exception ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_REQUEST",
                "Send a positive whole amount and a UUID in the Idempotency-Key header"));
    }
}
