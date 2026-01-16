package com.digitalpartner.bankingapp.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digitalpartner.bankingapp.entities.Client;


public interface ClientRepository extends JpaRepository<Client, Long> {
	   Optional<Client> findByEmail(String email);
	   boolean existsByEmail(String email);
	   boolean existsByAccountNumber(String accountNumber);
//	   Client findByAccountNumber(String accountNumber);
	   Optional<Client> findByAccountNumber(String accountNumber);
   
}
