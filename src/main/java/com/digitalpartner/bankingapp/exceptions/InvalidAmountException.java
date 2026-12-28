package com.digitalpartner.bankingapp.exceptions;

/** A missing, zero or negative amount. A negative debit would add money. */
public class InvalidAmountException extends RuntimeException {

    public InvalidAmountException() {
        super("Amount must be greater than zero");
    }
}
