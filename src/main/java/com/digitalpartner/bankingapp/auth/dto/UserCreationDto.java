package com.digitalpartner.bankingapp.auth.dto;

import com.digitalpartner.bankingapp.auth.entity.BankUserRole;
import com.digitalpartner.bankingapp.entities.EGender;

public record UserCreationDto( 
		String name,  String email, String password,  
		BankUserRole role,  String telephone, EGender gender ) { }
