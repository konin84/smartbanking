package com.digitalpartner.bankingapp.services;

import java.util.List;

import com.digitalpartner.bankingapp.dto.AccountRequest;
import com.digitalpartner.bankingapp.dto.AccountResponse;
import com.digitalpartner.bankingapp.dto.AccountUpdateRequest;
import com.digitalpartner.bankingapp.dto.ClientSignatureResponse;

public interface AccountService {

    AccountResponse createAccount(AccountRequest request);

    List<AccountResponse> getAllAccounts();

    AccountResponse getAccountById(Long id);

    AccountResponse getAccountByNumber(String accountNumber);

    AccountResponse updateAccount(Long id, AccountUpdateRequest request);

    void deleteAccount(Long id);

    ClientSignatureResponse  getClientSignatureByAccountNumber(String accountNumber);

}
