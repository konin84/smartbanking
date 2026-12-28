package com.digitalpartner.bankingapp.atm;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AtmOperationRepository extends JpaRepository<AtmOperation, Long> {

    Optional<AtmOperation> findByAccountIdAndIdempotencyKey(Long accountId, String idempotencyKey);
}
