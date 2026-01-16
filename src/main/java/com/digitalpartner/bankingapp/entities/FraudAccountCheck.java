package com.digitalpartner.bankingapp.entities;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level=AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "fraud_account_checks")
public class FraudAccountCheck {
	
	 @Id
	 @GeneratedValue(strategy = GenerationType.UUID)
	 String id;
	 String accountNumberHash;
	 int riskScore;
	 @Enumerated(EnumType.STRING)
	 FraudDecision decision; 
	 @Column(length = 500)
	 String reasons; 
	 @CreationTimestamp
	 LocalDateTime createdAt;

}
