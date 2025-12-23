package com.digitalpartner.services;

import com.digitalpartner.dto.BankResponse;
import com.digitalpartner.dto.ClientRequest;
import com.digitalpartner.dto.CreditDebitRequest;
import com.digitalpartner.dto.EnquiryRequest;
import com.digitalpartner.dto.TransferRequest;

public interface ClientService {
	BankResponse createAccount(ClientRequest clientRequest);
	BankResponse balanceEnquiry(EnquiryRequest enquiryRequest);
	String nameEnquiry(EnquiryRequest enquiryRequest);
	BankResponse creditAccount(CreditDebitRequest creditDebitRequest);
	BankResponse debitAccount(CreditDebitRequest creditDebitRequest);
	BankResponse transfer (TransferRequest transferRequest);
	
	  
	
}
