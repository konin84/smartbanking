package com.digitalpartner.bankingapp.dto;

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
    private String gender; // "M" or "F"

    private String email;
    private String phoneNumber;
    private String alternativePhoneNumber;

    private String address;
    private String stateOfOrigin;
}