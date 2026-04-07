package com.digitalpartner.bankingapp.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.digitalpartner.bankingapp.entities.Account;
import com.digitalpartner.bankingapp.entities.Transactions;
// UUID is replace by string
@Repository
public interface TransactionsRepository extends JpaRepository<Transactions, Long> {

    // Get all transactions for a specific account
    List<Transactions> findByAccount(Account account);

    // Optional: find by reference number
    Transactions findByReference(String reference);
}	