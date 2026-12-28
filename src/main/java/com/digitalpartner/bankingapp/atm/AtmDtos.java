package com.digitalpartner.bankingapp.atm;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Request and response bodies of the ATM API. */
public final class AtmDtos {

    private AtmDtos() {
    }

    /** Whole francs only: XOF has no cents. */
    public record WithdrawalRequest(@NotNull @Positive @Digits(integer = 12, fraction = 0) BigDecimal amount) {
    }

    public record BalanceResponse(String accountNumber, String accountName, BigDecimal balance, String currency) {
    }

    public record WithdrawalResponse(String reference, String accountNumber, BigDecimal amount,
                                     BigDecimal balanceAfter) {
    }

    /** The code is stable, so the ATM can tell a refusal from a failure. */
    public record ErrorResponse(String code, String error) {
    }
}
