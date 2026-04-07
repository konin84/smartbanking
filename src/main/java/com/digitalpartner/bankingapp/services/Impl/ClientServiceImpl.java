package com.digitalpartner.bankingapp.services.Impl;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.digitalpartner.bankingapp.auth.entity.BankUser;
import com.digitalpartner.bankingapp.auth.services.AuthenticationService;
import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.ClientRequest;
import com.digitalpartner.bankingapp.dto.ClientResponse;
import com.digitalpartner.bankingapp.entities.Account;
import com.digitalpartner.bankingapp.entities.Client;
import com.digitalpartner.bankingapp.entities.EAccountType;
import com.digitalpartner.bankingapp.entities.EGender;
import com.digitalpartner.bankingapp.entities.EKycStatus;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.repositories.AccountRepository;
import com.digitalpartner.bankingapp.repositories.ClientRepository;
import com.digitalpartner.bankingapp.services.ClientService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;
    
    @Autowired AuthenticationService authenticationService;
    



    @Override
    public List<ClientResponse> getAllClients() {
        return clientRepository.findAll().stream().map(client -> {
            Account account = client.getAccounts() != null && !client.getAccounts().isEmpty()
                    ? client.getAccounts().get(0) : null;

            return ClientResponse.builder()
                    .id(client.getId())
                    .firstName(client.getFirstName())
                    .lastName(client.getLastName())
                    .otherName(client.getOtherName())
                    .gender(client.getGender() != null ? client.getGender().name() : null)
                    .email(client.getEmail())
                    .phoneNumber(client.getPhoneNumber())
                    .accountNumber(account != null ? account.getAccountNumber() : null)
                    .accountBalance(account != null ? account.getBalance() : null)
                    .status(client.getStatus().name())
                    .kycStatus(client.getKycStatus().name())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public ClientResponse getClientById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        Account account = client.getAccounts() != null && !client.getAccounts().isEmpty()
                ? client.getAccounts().get(0) : null;

        return ClientResponse.builder()
                .id(client.getId())
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .otherName(client.getOtherName())
                .gender(client.getGender() != null ? client.getGender().name() : null)
                .email(client.getEmail())
                .phoneNumber(client.getPhoneNumber())
                .accountNumber(account != null ? account.getAccountNumber() : null)
                .accountBalance(account != null ? account.getBalance() : null)
                .status(client.getStatus().name())
                .kycStatus(client.getKycStatus().name())
                .build();
    }


    @Override
    public void deleteClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        clientRepository.delete(client);
    }

    // -------------------------------
    // Utility: Generate a random account number
    // -------------------------------
    private String generateAccountNumber() {
        // Example: 10-digit number
        return String.valueOf(1000000000L + (long)(Math.random() * 899999999L));
    }

    
    @Override
    public BankResponse uploadSignature(Long clientId, MultipartFile file) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        String fileName = "signature_" + clientId + "_" + System.currentTimeMillis() + ".png";

        try {

            Path uploadPath = Paths.get("uploads");

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);

            Files.write(filePath, file.getBytes());

            client.setSignatureUrl(fileName);
            client.setSignatureUploadedAt(LocalDateTime.now());

            clientRepository.save(client);

            return BankResponse.builder()
                    .responseCode("00")
                    .responseMessage("Signature uploaded successfully")
                    .build();

        } catch (Exception e) {
            return BankResponse.builder()
                    .responseCode("99")
                    .responseMessage("Failed to upload signature")
                    .build();
        }
    }
    
    

    @Override
    public String getSignature(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        return client.getSignatureUrl();
    }

    @Override
    public BankResponse updateSignature(Long clientId, MultipartFile file) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        // delete old signature if exists
        if (client.getSignatureUrl() != null) {
            try {
                Path oldFile = Paths.get("uploads").resolve(client.getSignatureUrl());
                Files.deleteIfExists(oldFile);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // upload new signature
        return uploadSignature(clientId, file);
    }
    

    @Override
    public BankResponse deleteSignature(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        try {

            if (client.getSignatureUrl() != null) {
                Path filePath = Paths.get("uploads").resolve(client.getSignatureUrl());
                Files.deleteIfExists(filePath);
            }

            client.setSignatureUrl(null);
            client.setSignatureUploadedAt(null);

            clientRepository.save(client);

            return BankResponse.builder()
                    .responseCode("00")
                    .responseMessage("Signature deleted successfully")
                    .build();

        } catch (Exception e) {
            return BankResponse.builder()
                    .responseCode("99")
                    .responseMessage("Failed to delete signature")
                    .build();
        }
    }

    @Override
    public ClientResponse createClient(ClientRequest request, MultipartFile signature) {
        // -------------------------------
        // 1. Save Client
        // -------------------------------
        Client client = new Client();
        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setOtherName(request.getOtherName());
        if (request.getGender() != null) {
            try {
                client.setGender(EGender.valueOf(request.getGender().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid gender value: " + request.getGender());
            }
        }
        client.setEmail(request.getEmail());
        client.setPhoneNumber(request.getPhoneNumber());
        client.setAlternativePhoneNumber(request.getAlternativePhoneNumber());
        client.setAddress(request.getAddress());
        client.setStateOfOrigin(request.getStateOfOrigin());
        client.setStatus(EStatus.ACTIVE);
        BankUser currentUser = authenticationService.getCurrentUser();
        client.setCreatedBy(currentUser);
        client.setKycStatus(EKycStatus.PENDING);

        Client savedClient = clientRepository.save(client);

        // -------------------------------
        // 2. Upload signature if provided
        // -------------------------------
        if (signature != null && !signature.isEmpty()) {
            uploadSignature(savedClient.getId(), signature);
        }

        // -------------------------------
        // 3. Create Account for Client
        // -------------------------------
        Account account = new Account();
        account.setClient(savedClient);
        account.setAccountNumber(generateAccountNumber());
        account.setBalance(BigDecimal.ZERO);
        account.setAccountType(EAccountType.SAVINGS);
        account.setStatus(EStatus.ACTIVE);
        Account savedAccount = accountRepository.save(account);

        // -------------------------------
        // 4. Build ClientResponse
        // -------------------------------
        return ClientResponse.builder()
                .id(savedClient.getId())
                .firstName(savedClient.getFirstName())
                .lastName(savedClient.getLastName())
                .otherName(savedClient.getOtherName())
                .gender(savedClient.getGender() != null ? savedClient.getGender().name() : null)
                .email(savedClient.getEmail())
                .phoneNumber(savedClient.getPhoneNumber())
                .accountNumber(savedAccount.getAccountNumber())
                .accountBalance(savedAccount.getBalance())
                .status(savedClient.getStatus().name())
                .kycStatus(savedClient.getKycStatus().name())
                .signatureUrl(savedClient.getSignatureUrl())
                .signatureUploadedAt(savedClient.getSignatureUploadedAt())
                .build();
    }

    @Override
    public ClientResponse updateClient(Long id, ClientRequest request, MultipartFile signature) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setOtherName(request.getOtherName());
        if (request.getGender() != null) {
            try {
                client.setGender(EGender.valueOf(request.getGender().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid gender value: " + request.getGender());
            }
        }
        client.setEmail(request.getEmail());
        client.setPhoneNumber(request.getPhoneNumber());
        client.setAlternativePhoneNumber(request.getAlternativePhoneNumber());
        client.setAddress(request.getAddress());
        client.setStateOfOrigin(request.getStateOfOrigin());

        // -------------------------------
        // 1. Upload signature if provided
        // -------------------------------
        if (signature != null && !signature.isEmpty()) {
            updateSignature(client.getId(), signature);
        }

        Client updatedClient = clientRepository.save(client);

        Account account = updatedClient.getAccounts() != null && !updatedClient.getAccounts().isEmpty()
                ? updatedClient.getAccounts().get(0) : null;

        // -------------------------------
        // 2. Build ClientResponse
        // -------------------------------
        return ClientResponse.builder()
                .id(updatedClient.getId())
                .firstName(updatedClient.getFirstName())
                .lastName(updatedClient.getLastName())
                .otherName(updatedClient.getOtherName())
                .gender(updatedClient.getGender() != null ? updatedClient.getGender().name() : null)
                .email(updatedClient.getEmail())
                .phoneNumber(updatedClient.getPhoneNumber())
                .accountNumber(account != null ? account.getAccountNumber() : null)
                .accountBalance(account != null ? account.getBalance() : null)
                .status(updatedClient.getStatus().name())
                .kycStatus(updatedClient.getKycStatus().name())
                .signatureUrl(updatedClient.getSignatureUrl())
                .signatureUploadedAt(updatedClient.getSignatureUploadedAt())
                .build();
    }
}