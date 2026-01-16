package com.digitalpartner.bankingapp.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FraudResultResponse {
	 private int riskScore;
	 private String decision;
	 private List<String> reasons;
}
