package com.digitalpartner.bankingapp.emailmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Generates getters, setters, toString, equals, and hashCode
@Builder // <--- THIS IS THE FIX. It generates the .builder() method.
@AllArgsConstructor // Builder needs a constructor with all arguments
@NoArgsConstructor // Good practice to also have a no-args constructor
public class EmailDetails {
     String recipient;
     String subject;
     String messageBody;
     String attachment;
}