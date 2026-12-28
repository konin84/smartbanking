package com.digitalpartner.bankingapp.atm;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digitalpartner.bankingapp.atm.AtmDtos.BalanceResponse;
import com.digitalpartner.bankingapp.atm.AtmDtos.WithdrawalResponse;
import com.digitalpartner.bankingapp.entities.Account;
import com.digitalpartner.bankingapp.entities.Client;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.entities.ETransactionType;
import com.digitalpartner.bankingapp.entities.Transactions;
import com.digitalpartner.bankingapp.repositories.AccountRepository;
import com.digitalpartner.bankingapp.repositories.TransactionsRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AtmService {

    /** The only currency the ATM dispenses. */
    private static final String CURRENCY = "XOF";

    private final AccountRepository accounts;
    private final TransactionsRepository transactions;
    private final AtmOperationRepository operations;

    @Transactional(readOnly = true)
    public BalanceResponse balance(String accountNumber) {
        Account account = accounts.findByAccountNumber(accountNumber).orElseThrow(AtmService::accountNotFound);
        requireUsable(account);
        return new BalanceResponse(account.getAccountNumber(), fullName(account.getClient()),
                account.getBalance(), account.getCurrency());
    }

    /**
     * The row lock makes the replay check, the balance check and the debit one
     * step. The replay check comes first: a retry must get its receipt even if
     * the account has since been emptied or suspended.
     */
    @Transactional
    public WithdrawalResponse withdraw(String accountNumber, BigDecimal amount, UUID idempotencyKey) {
        Account account = accounts.findForUpdateByAccountNumber(accountNumber)
                .orElseThrow(AtmService::accountNotFound);

        Optional<AtmOperation> previous =
                operations.findByAccountIdAndIdempotencyKey(account.getId(), idempotencyKey.toString());
        if (previous.isPresent()) {
            if (previous.get().getAmount().compareTo(amount) != 0) {
                throw new AtmRefusedException(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED",
                        "This Idempotency-Key was already used for a different amount");
            }
            return toResponse(account, previous.get());
        }

        requireUsable(account);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new AtmRefusedException(HttpStatus.UNPROCESSABLE_ENTITY, "INSUFFICIENT_FUNDS",
                    "Insufficient funds");
        }
        account.setBalance(account.getBalance().subtract(amount));

        LocalDateTime now = LocalDateTime.now();
        String reference = "ATM-" + UUID.randomUUID();

        Transactions line = new Transactions();
        line.setAccount(account);
        line.setAmount(amount);
        line.setTransactionType(ETransactionType.WITHDRAWAL);
        line.setReference(reference);
        line.setDescription("ATM withdrawal");
        line.setTransactionDate(now);
        line.setStatus(EStatus.SUCCESS);
        transactions.save(line);

        AtmOperation operation = operations.save(AtmOperation.builder()
                .accountId(account.getId())
                .idempotencyKey(idempotencyKey.toString())
                .reference(reference)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .createdAt(now)
                .build());
        return toResponse(account, operation);
    }

    private static void requireUsable(Account account) {
        if (account.getStatus() != EStatus.ACTIVE) {
            throw new AtmRefusedException(HttpStatus.UNPROCESSABLE_ENTITY, "ACCOUNT_NOT_ACTIVE",
                    "This account is not active");
        }
        if (!CURRENCY.equals(account.getCurrency())) {
            throw new AtmRefusedException(HttpStatus.UNPROCESSABLE_ENTITY, "CURRENCY_NOT_SUPPORTED",
                    "The ATM only serves " + CURRENCY + " accounts");
        }
    }

    private static WithdrawalResponse toResponse(Account account, AtmOperation operation) {
        return new WithdrawalResponse(operation.getReference(), account.getAccountNumber(),
                operation.getAmount(), operation.getBalanceAfter());
    }

    private static String fullName(Client client) {
        if (client == null) {
            return null;
        }
        return Stream.of(client.getFirstName(), client.getOtherName(), client.getLastName())
                .filter(name -> name != null && !name.isBlank())
                .collect(Collectors.joining(" "));
    }

    private static AtmRefusedException accountNotFound() {
        return new AtmRefusedException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Account not found");
    }
}
