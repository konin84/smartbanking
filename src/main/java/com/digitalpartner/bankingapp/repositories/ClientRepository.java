package com.digitalpartner.bankingapp.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.digitalpartner.bankingapp.entities.Client;


@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    // Find by email
    Optional<Client> findByEmail(String email);

    // Find by phone number
    Optional<Client> findByPhoneNumber(String phoneNumber);
    
    Optional<Client> findByAccountsAccountNumber(String accountNumber);

    // Check existence by email or phone
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
}