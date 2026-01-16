package com.digitalpartner.bankingapp.repositories;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digitalpartner.bankingapp.entities.FraudAccountCheck;

public interface FraudAccountCheckRepository extends JpaRepository<FraudAccountCheck, String>{
	
	long countByAccountNumberHashAndCreatedAtAfter(String accountNumberHash, LocalDateTime time);

}
