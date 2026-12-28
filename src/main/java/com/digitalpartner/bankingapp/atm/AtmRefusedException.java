package com.digitalpartner.bankingapp.atm;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/** A business rule refused the request: nothing was debited. */
@Getter
public class AtmRefusedException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public AtmRefusedException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
