package com.digitalpartner.bankingapp.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digitalpartner.bankingapp.entities.Transactions;
// UUID is replace by string
public interface TransactionsRepository extends JpaRepository<Transactions, String> {
	
	List<Transactions> findByAccountNumberAndCreatedAtBetween(
	        String accountNumber,
	        LocalDate start,
	        LocalDate end
	);

    List<Transactions> findByAccountNumberAndCreatedAtBefore(String accountNumber, LocalDate start);
    
    long countByAccountNumberAndCreatedAtAfter(String accountNumber, LocalDate date);

    @Query("""
    SELECT COALESCE(SUM(t.amount), 0)
    FROM Transactions t
    WHERE t.accountNumber = :accountNumber
    AND t.createdAt = CURRENT_DATE
    """)
    BigDecimal sumDailyAmount(String accountNumber);

    
    
    @Query("""
    	    SELECT COUNT(t)
    	    FROM Transactions t
    	    WHERE t.accountNumber = :accountNumber
    	      AND t.transactionType = 'DEBIT'
    	      AND DATE(t.createdAt) = :date
    	""")
    	int countTransfersForAccountOnDate(
    	        @Param("accountNumber") String accountNumber,
    	        @Param("date") LocalDate date
    	);

    
}