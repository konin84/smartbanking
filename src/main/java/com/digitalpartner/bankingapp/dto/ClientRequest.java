package com.digitalpartner.bankingapp.dto;

import com.digitalpartner.bankingapp.entities.EGender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder

@Data
public class ClientRequest {
    private String firstName;
    private String lastName;
    private String otherName;
    EGender gender;

    private String email;
    private String phoneNumber;
    private String alternativePhoneNumber;

    private String address;
    private String stateOfOrigin;
}