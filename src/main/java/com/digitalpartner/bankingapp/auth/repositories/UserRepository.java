package com.digitalpartner.bankingapp.auth.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.digitalpartner.bankingapp.auth.entity.BankUser;

@Repository
public interface UserRepository extends JpaRepository<BankUser, Long> {

    Optional<BankUser> findByEmail(String email);
    boolean existsByEmail(String email);
      
}