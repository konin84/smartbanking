package com.digitalpartner.bankingapp.services;

import java.util.List;

import com.digitalpartner.bankingapp.dto.AccountRequest;
import com.digitalpartner.bankingapp.dto.AccountResponse;
import com.digitalpartner.bankingapp.dto.ClientSignatureResponse;

public interface AccountService {

    AccountResponse createAccount(AccountRequest request);

    List<AccountResponse> getAllAccounts();

    AccountResponse getAccountById(Long id);

    void deleteAccount(Long id);
    
    ClientSignatureResponse  getClientSignatureByAccountNumber(String accountNumber);

}
