package com.digitalpartner.bankingapp.auth.dto;

import com.digitalpartner.bankingapp.auth.entity.BankUserRole;


public record AuthenticationResponse(String token, String name, String email, BankUserRole role) {}
