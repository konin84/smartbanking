package com.digitalpartner.bankingapp.services.Impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.digitalpartner.bankingapp.auth.entity.BankUser;
import com.digitalpartner.bankingapp.auth.services.AuthenticationService;
import com.digitalpartner.bankingapp.dto.AccountRequest;
import com.digitalpartner.bankingapp.dto.AccountResponse;
import com.digitalpartner.bankingapp.dto.AccountUpdateRequest;
import com.digitalpartner.bankingapp.dto.ClientSignatureResponse;
import com.digitalpartner.bankingapp.entities.Account;
import com.digitalpartner.bankingapp.entities.Client;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.repositories.AccountRepository;
import com.digitalpartner.bankingapp.repositories.ClientRepository;
import com.digitalpartner.bankingapp.services.AccountService;
import com.digitalpartner.bankingapp.utils.BankAccountDetails;
import com.digitalpartner.bankingapp.utils.BankAccountGenerator;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final BankAccountGenerator bankAccountGenerator;
    private final AuthenticationService authenticationService;

    @Override
    public AccountResponse createAccount(AccountRequest request) {

        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        BankUser currentUser = authenticationService.getCurrentUser();

        Long sequence = accountRepository.count() + 1;

        BankAccountDetails details =
                bankAccountGenerator.generateRib(sequence);

        Account account = Account.builder()
                .accountNumber(details.getAccountNumber())
                .bankCode(details.getBankCode())
                .branchCode(details.getBranchCode())
                .ribKey(details.getRibKey())
                .iban(details.getIban())
                .balance(BigDecimal.ZERO)
                .currency(request.getCurrency())
                .accountType(request.getAccountType())
                .status(EStatus.ACTIVE)
                .client(client)
                .createdBy(currentUser)
                .build();

        Account savedAccount = accountRepository.save(account);

        return mapToResponse(savedAccount);
    }

    @Override
    public List<AccountResponse> getAllAccounts() {

        return accountRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AccountResponse getAccountById(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return mapToResponse(account);
    }

    @Override
    public AccountResponse getAccountByNumber(String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        return mapToResponse(account);
    }

    @Override
    public AccountResponse updateAccount(Long id, AccountUpdateRequest request) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (request.getAccountNumber() != null) account.setAccountNumber(request.getAccountNumber());
        if (request.getAccountType() != null) account.setAccountType(request.getAccountType());
        if (request.getBankCode() != null) account.setBankCode(request.getBankCode());
        if (request.getBranchCode() != null) account.setBranchCode(request.getBranchCode());
        if (request.getCurrency() != null) account.setCurrency(request.getCurrency());
        if (request.getIban() != null) account.setIban(request.getIban());
        if (request.getRibKey() != null) account.setRibKey(request.getRibKey());

        Account savedAccount = accountRepository.save(account);

        return mapToResponse(savedAccount);
    }

    @Override
    public void deleteAccount(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        accountRepository.delete(account);
    }

    private AccountResponse mapToResponse(Account account) {

        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .bankCode(account.getBankCode())
                .branchCode(account.getBranchCode())
                .ribKey(account.getRibKey())
                .iban(account.getIban())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .accountType(account.getAccountType().name())
                .status(account.getStatus().name())
                .build();
    }

    @Override
    public ClientSignatureResponse getClientSignatureByAccountNumber(String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        System.out.println("Account found: " + account.getAccountNumber());
        System.out.println("Client: " + account.getClient());          // is this null?
        System.out.println("Signature URL: " + (account.getClient() != null 
                ? account.getClient().getSignatureUrl() : "CLIENT IS NULL"));

        Client client = account.getClient();

        if (client == null) {
            throw new RuntimeException("No client linked to account: " + accountNumber);
        }

        String fullName = Stream.of(client.getFirstName(), client.getOtherName(), client.getLastName())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));

        System.out.println("Full name: " + fullName);
        System.out.println("Signature URL: " + client.getSignatureUrl());

        return ClientSignatureResponse.builder()
                .accountNumber(accountNumber)
                .fullName(fullName)
                .signatureUrl(client.getSignatureUrl())
                .build();
    }	
}