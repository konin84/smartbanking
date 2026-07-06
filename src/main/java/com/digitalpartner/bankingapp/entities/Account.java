package com.digitalpartner.bankingapp.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.digitalpartner.bankingapp.auth.entity.BankUser;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true)
    String accountNumber;

    @Column(unique = true)
    String iban;

    String currency;
    
    String bankCode;
    
    String branchCode;
    
    String ribKey;
    @Enumerated(EnumType.STRING)
    EAccountType accountType;
    
    BigDecimal balance;


    @Enumerated(EnumType.STRING)
    EStatus status;

    // Relationship with Client
    @ManyToOne
    @JoinColumn(name = "client_id")
    Client client;

    // Relationship with Transaction
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    List<Transactions> transactions;

    @CreationTimestamp
    LocalDateTime createdAt;

    @UpdateTimestamp
    LocalDateTime modifiedAt;
    // -------------------------------
    // Track who created this account
    // -------------------------------
    @ManyToOne
    @JoinColumn(name = "created_by")
    private BankUser createdBy;
}