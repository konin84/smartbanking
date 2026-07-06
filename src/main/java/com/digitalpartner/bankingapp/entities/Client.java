package com.digitalpartner.bankingapp.entities;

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
import jakarta.validation.constraints.Email;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String firstName;

    String lastName;

    String otherName;

    @Enumerated(EnumType.STRING)
    EGender gender;

    String address;

    String stateOfOrigin;

    @Email
    String email;

    String phoneNumber;

    String alternativePhoneNumber;

    // KYC
    @Enumerated(EnumType.STRING)
    EKycStatus kycStatus;

    String kycVerifiedBy;

    LocalDateTime kycVerifiedDate;

    @Enumerated(EnumType.STRING)
    EStatus status;

    // Relationship
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    List<Account> accounts;

    @CreationTimestamp
    LocalDateTime createdAt;

    @UpdateTimestamp
    LocalDateTime modifiedAt;
    
    @Column(name = "signature_url")
    String signatureUrl;

    // Only populated when the signature is stored in Cloudinary (render profile);
    // null for local-disk-stored signatures (dev/test).
    @Column(name = "signature_public_id")
    String signaturePublicId;

    @Column(name = "signature_uploaded_at")
    LocalDateTime signatureUploadedAt;
    // -------------------------------
    // Track who created this account
    // -------------------------------
    @ManyToOne
    @JoinColumn(name = "created_by")
    private BankUser createdBy;

}
