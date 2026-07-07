package com.digitalpartner.bankingapp.services;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.ClientRequest;
import com.digitalpartner.bankingapp.dto.ClientResponse;

public interface ClientService {

    // Create client with optional signature
    ClientResponse createClient(ClientRequest clientRequest, MultipartFile signature);

    List<ClientResponse> getAllClients();

    ClientResponse getClientById(Long id);

    ClientResponse getClientByAccountNumber(String accountNumber);

    // Update client with optional signature
    ClientResponse updateClient(Long id, ClientRequest clientRequest, MultipartFile signature);

    void deleteClient(Long id);
    
    // Signature management
    BankResponse uploadSignature(Long clientId, MultipartFile file);

    String getSignature(Long clientId);
    
    String getClientSignature(String accountNumber);

    BankResponse updateSignature(Long clientId, MultipartFile file);

    BankResponse deleteSignature(Long clientId);
    
    
}