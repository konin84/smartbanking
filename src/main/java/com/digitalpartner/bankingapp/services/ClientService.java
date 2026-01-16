package com.digitalpartner.bankingapp.services;

import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.ClientRequest;
import com.digitalpartner.bankingapp.dto.CreditDebitRequest;
import com.digitalpartner.bankingapp.dto.EnquiryRequest;
import com.digitalpartner.bankingapp.dto.TransferRequest;

public interface ClientService {
	BankResponse createAccount(ClientRequest clientRequest);
	BankResponse balanceEnquiry(EnquiryRequest enquiryRequest);
	String nameEnquiry(EnquiryRequest enquiryRequest);
	BankResponse creditAccount(CreditDebitRequest creditDebitRequest);
	BankResponse debitAccount(CreditDebitRequest creditDebitRequest);
	BankResponse transfer (TransferRequest transferRequest); 
}
