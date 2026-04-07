package com.digitalpartner.bankingapp.auth.dto;

import com.digitalpartner.bankingapp.entities.EGender;

public record UserCreationDto( String name,  String email, String password,  String telephone, EGender gender ) { }
