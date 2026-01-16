package com.digitalpartner.bankingapp.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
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
@Table(name="clients")
public class Client {
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	@NotNull
	String firstName;
	@NotNull
	String lastName;
	String otherName;
	@Enumerated(EnumType.STRING) // ✅ REQUIRED
	@Column(name="gender")
	EGender gender;
	String address;
	String stateOfOrogin;
	String accountNumber;  
	BigDecimal accountBalance;
	@Email
	String email;
	String phoneNumber;
	String alternativePhoneNumber;
	@Enumerated(EnumType.STRING) // ✅ REQUIRED
    @Column(nullable = false)
	EStatus status;
	@CreationTimestamp
	LocalDateTime createdAt;
	@UpdateTimestamp
	LocalDateTime modifiedAt;
	

}
