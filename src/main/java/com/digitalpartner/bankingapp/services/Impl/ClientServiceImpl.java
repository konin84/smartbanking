package com.digitalpartner.bankingapp.services.Impl;

import java.math.BigDecimal;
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
import com.digitalpartner.bankingapp.entities.EKycStatus;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.repositories.AccountRepository;
import com.digitalpartner.bankingapp.repositories.ClientRepository;
import com.digitalpartner.bankingapp.services.ClientService;
import com.digitalpartner.bankingapp.storage.SignatureStorageResult;
import com.digitalpartner.bankingapp.storage.SignatureStorageService;
import com.digitalpartner.bankingapp.utils.BankAccountDetails;
import com.digitalpartner.bankingapp.utils.BankAccountGenerator;

import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;
    private final SignatureStorageService signatureStorageService;
    private final BankAccountGenerator bankAccountGenerator;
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
                    .bankCode(account != null ? account.getBankCode() : null)
                    .branchCode(account != null ? account.getBranchCode() : null)
                    .ribKey(account != null ? account.getRibKey() : null)
                    .iban(account != null ? account.getIban() : null)
                    .currency(account != null ? account.getCurrency() : null)
                    .status(client.getStatus().name())
                    .kycStatus(client.getKycStatus().name())
                    .signatureUrl(client.getSignatureUrl())
                    .signatureUploadedAt(client.getSignatureUploadedAt())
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
                .bankCode(account != null ? account.getBankCode() : null)
                .branchCode(account != null ? account.getBranchCode() : null)
                .ribKey(account != null ? account.getRibKey() : null)
                .iban(account != null ? account.getIban() : null)
                .currency(account != null ? account.getCurrency() : null)
                .status(client.getStatus().name())
                .kycStatus(client.getKycStatus().name())
                .build();
    }

    @Override
    public ClientResponse getClientByAccountNumber(String accountNumber) {
        Client client = clientRepository.findByAccountsAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Client not found for account: " + accountNumber));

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
                .bankCode(account != null ? account.getBankCode() : null)
                .branchCode(account != null ? account.getBranchCode() : null)
                .ribKey(account != null ? account.getRibKey() : null)
                .iban(account != null ? account.getIban() : null)
                .currency(account != null ? account.getCurrency() : null)
                .status(client.getStatus().name())
                .kycStatus(client.getKycStatus().name())
                .signatureUrl(client.getSignatureUrl())
                .signatureUploadedAt(client.getSignatureUploadedAt())
                .build();
    }


    @Override
    public void deleteClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        clientRepository.delete(client);
    }

    @Override
    public String getSignature(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        return client.getSignatureUrl();
    }


    @Override
    public BankResponse deleteSignature(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        try {

            signatureStorageService.delete(new SignatureStorageResult(client.getSignatureUrl(), client.getSignaturePublicId()));

            client.setSignatureUrl(null);
            client.setSignaturePublicId(null);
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
        client.setGender(request.getGender());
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
        Long sequence = accountRepository.count() + 1;
        BankAccountDetails details = bankAccountGenerator.generateRib(sequence);

        Account account = new Account();
        account.setClient(savedClient);
        account.setAccountNumber(details.getAccountNumber());
        account.setBankCode(details.getBankCode());
        account.setBranchCode(details.getBranchCode());
        account.setRibKey(details.getRibKey());
        account.setIban(details.getIban());
        account.setCurrency("XOF");
        account.setBalance(BigDecimal.ZERO);
        account.setAccountType(EAccountType.SAVINGS);
        account.setStatus(EStatus.ACTIVE);
        account.setCreatedBy(currentUser);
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
                .bankCode(savedAccount.getBankCode())
                .branchCode(savedAccount.getBranchCode())
                .ribKey(savedAccount.getRibKey())
                .iban(savedAccount.getIban())
                .currency(savedAccount.getCurrency())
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
        client.setGender(request.getGender());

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
                .bankCode(account != null ? account.getBankCode() : null)
                .branchCode(account != null ? account.getBranchCode() : null)
                .ribKey(account != null ? account.getRibKey() : null)
                .iban(account != null ? account.getIban() : null)
                .currency(account != null ? account.getCurrency() : null)
                .status(updatedClient.getStatus().name())
                .kycStatus(updatedClient.getKycStatus().name())
                .signatureUrl(updatedClient.getSignatureUrl())
                .signatureUploadedAt(updatedClient.getSignatureUploadedAt())
                .build();
    }

    
    @Override
    public BankResponse uploadSignature(Long clientId, MultipartFile file) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        try {
            SignatureStorageResult stored = signatureStorageService.upload(clientId, file);

            client.setSignatureUrl(stored.url());
            client.setSignaturePublicId(stored.publicId());
            client.setSignatureUploadedAt(LocalDateTime.now());

            clientRepository.save(client);

            return BankResponse.builder()
                    .responseCode("00")
                    .responseMessage("Signature uploaded successfully")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return BankResponse.builder()
                    .responseCode("99")
                    .responseMessage("Failed to upload signature")
                    .build();
        }
    }


    @Override
    public BankResponse updateSignature(Long clientId, MultipartFile file) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        try {

            // Validate file
            if (file == null || file.isEmpty()) {
                return BankResponse.builder()
                        .responseCode("99")
                        .responseMessage("Signature file is empty")
                        .build();
            }

            // 1. Delete old signature if exists
            signatureStorageService.delete(new SignatureStorageResult(client.getSignatureUrl(), client.getSignaturePublicId()));

            // 2. Upload new signature
            SignatureStorageResult stored = signatureStorageService.upload(clientId, file);

            // 3. Update client
            client.setSignatureUrl(stored.url());
            client.setSignaturePublicId(stored.publicId());
            client.setSignatureUploadedAt(LocalDateTime.now());

            clientRepository.save(client);

            return BankResponse.builder()
                    .responseCode("00")
                    .responseMessage("Signature updated successfully")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();

            return BankResponse.builder()
                    .responseCode("99")
                    .responseMessage("Failed to update signature")
                    .build();
        }
    }

	@Override
	public String getClientSignature(String accountNumber) {
		  Client client = clientRepository.findByAccountsAccountNumber(accountNumber)
	                .orElseThrow(() -> new RuntimeException("Client not found"));

	        return client.getSignatureUrl();
	}
}