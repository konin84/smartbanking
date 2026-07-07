package com.digitalpartner.bankingapp.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.ClientRequest;
import com.digitalpartner.bankingapp.dto.ClientResponse;
import com.digitalpartner.bankingapp.services.ClientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/clients")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
@Tag(name = "CLIENT MANAGEMENT", description = "APIs for managing bank clients")
public class ClientController {

    private final ClientService clientService;
    

    // -------------------------------
    // CREATE CLIENT WITH SIGNATURE
    // -------------------------------
    @PostMapping
    @Operation(summary = "Create a new client", description = "Create a client and upload signature")
    @ApiResponse(responseCode = "201", description = "Client created successfully")
    public ResponseEntity<ClientResponse> createClient(
            @ModelAttribute ClientRequest clientRequest,
            @RequestParam(value = "signature", required = false) MultipartFile signature
    ) {
        ClientResponse response = clientService.createClient(clientRequest, signature);
        return ResponseEntity.status(201).body(response);
    }

    // -------------------------------
    // GET ALL CLIENTS
    // -------------------------------
    @GetMapping
    @Operation(summary = "Get all clients", description = "Retrieve a list of all clients")
    public ResponseEntity<List<ClientResponse>> getAllClients() {
        List<ClientResponse> clients = clientService.getAllClients();
        return ResponseEntity.ok(clients);
    }

    // -------------------------------
    // GET CLIENT BY ID
    // -------------------------------
    @GetMapping("/{id}")
    @Operation(summary = "Get client by ID", description = "Retrieve a client by their ID")
    public ResponseEntity<ClientResponse> getClientById(@PathVariable Long id) {
        ClientResponse client = clientService.getClientById(id);
        return ResponseEntity.ok(client);
    }

    // -------------------------------
    // GET CLIENT BY ACCOUNT NUMBER (public — used by chequefraudalert)
    // -------------------------------
    @GetMapping("/by-account-number/{accountNumber}")
    @Operation(summary = "Get client by account number", description = "Public lookup used by the fraud-detection integration")
    public ResponseEntity<ClientResponse> getClientByAccountNumber(@PathVariable String accountNumber) {
        ClientResponse client = clientService.getClientByAccountNumber(accountNumber);
        return ResponseEntity.ok(client);
    }

    // -------------------------------
    // UPDATE CLIENT
    // -------------------------------
    @PutMapping("/{id}")
    @Operation(summary = "Update client information", description = "Update client details by ID")
    public ResponseEntity<ClientResponse> updateClient(
            @PathVariable Long id,
            @ModelAttribute ClientRequest clientRequest,
            @RequestParam(value = "signature", required = false) MultipartFile signature
    ) {
        ClientResponse updated = clientService.updateClient(id, clientRequest, signature);
        return ResponseEntity.ok(updated);
    }

    // -------------------------------
    // DELETE CLIENT
    // -------------------------------
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a client", description = "Delete a client by ID")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------
    // UPLOAD SIGNATURE
    // -------------------------------
    @PostMapping("/{clientId}/signature")
    @Operation(summary = "Upload client signature")
    public ResponseEntity<BankResponse> uploadSignature(
            @PathVariable Long clientId,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(clientService.uploadSignature(clientId, file));
    }
    
    @GetMapping("/{accountNumber}/signature")
    public ResponseEntity<?> getClientSignature(@PathVariable String accountNumber) {

        String signatureUrl = clientService.getClientSignature(accountNumber);

        return ResponseEntity.ok(Map.of(
                "signatureUrl", signatureUrl
        ));
    }

    // -------------------------------
    // GET SIGNATURE
    // -------------------------------
    @GetMapping("/{clientId}/get-signature")
    @Operation(summary = "Get client signature")
    public ResponseEntity<String> getSignature(@PathVariable Long clientId) {
        return ResponseEntity.ok(clientService.getSignature(clientId));
    }
    
 
    // -------------------------------
    // DELETE SIGNATURE
    // -------------------------------
    @DeleteMapping("/{clientId}/signature")
    @Operation(summary = "Delete client signature")
    public ResponseEntity<BankResponse> deleteSignature(@PathVariable Long clientId) {
        return ResponseEntity.ok(clientService.deleteSignature(clientId));
    }
    
}