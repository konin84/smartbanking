package com.digitalpartner.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digitalpartner.dto.BankResponse;
import com.digitalpartner.dto.ClientRequest;
import com.digitalpartner.dto.CreditDebitRequest;
import com.digitalpartner.dto.EnquiryRequest;
import com.digitalpartner.services.ClientService;

import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin(origins = "*", maxAge = 19000)
@RestController
@RequestMapping("/api/v1/client/")
@Tag(name="CLIENT APIs MANAGEMENT")
public class ClientController {
	
	@Autowired ClientService clientService;
	
	@PostMapping
	 public ResponseEntity<BankResponse> createClient(@RequestBody ClientRequest clientRequest) {
        BankResponse response = clientService.createAccount(clientRequest);
        return ResponseEntity.ok(response);
    }
	
	@PostMapping("credit-account")
	 public ResponseEntity<BankResponse> creditClientAccount(@RequestBody CreditDebitRequest creditRequest) {
       BankResponse response = clientService.creditAccount(creditRequest);
       return ResponseEntity.ok(response);
   }
	
	
	@PostMapping("debit-account")
	 public ResponseEntity<BankResponse> debitClientAccount(@RequestBody CreditDebitRequest debitRequest) {
      BankResponse response = clientService.debitAccount(debitRequest);
      return ResponseEntity.ok(response);
  }
	
	
	@PostMapping("banlance/enquiry")
	 public ResponseEntity<BankResponse> balanceEnquiry(@RequestBody EnquiryRequest balanceEnquiry) {
       BankResponse response = clientService.balanceEnquiry(balanceEnquiry);
       return ResponseEntity.ok(response);
   }
	
	@PostMapping("name/enquiry")
	 public ResponseEntity<String> clientNameEnquiry(@RequestBody EnquiryRequest nameEnquiry) {
      String response = clientService.nameEnquiry(nameEnquiry);
      return ResponseEntity.ok(response);
  }
	
	
	@GetMapping("/nameEnquiry")
	public ResponseEntity<String> nameEnquiry(@RequestParam String accountNumber) { 
	    EnquiryRequest request = new EnquiryRequest();
	    request.setAccountNumber(accountNumber); 
	    return ResponseEntity.ok(clientService.nameEnquiry(request));
	}
	
	
	@GetMapping("/nameEnquiry/{accountNumber}")
	public ResponseEntity<String> namechekEnquiry( @PathVariable String accountNumber) { 
	    EnquiryRequest request = new EnquiryRequest();
	    request.setAccountNumber(accountNumber);

	    return ResponseEntity.ok(clientService.nameEnquiry(request));
	}

	

}


















