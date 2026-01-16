package com.digitalpartner.bankingapp.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Entity;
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
@Table(name="transactions")
public class Transactions {

	@Id 
	@GeneratedValue(strategy = GenerationType.UUID)
	String transactionId;
	String transactionType;
	BigDecimal amount;
	String accountNumber;
	String status;
	@CreationTimestamp
	LocalDate createdAt;
	@UpdateTimestamp
	LocalDate modifiedAt;
	
}
