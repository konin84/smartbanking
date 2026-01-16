package com.digitalpartner.bankingapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;

@SpringBootApplication
@EnableAsync
@EnableRetry // This enables the retry mechanism	

@OpenAPIDefinition(
		
		info = @Info(
				title="Smart banking app backend",
				description = "This is the backend APIs for the smart bank",
				version = "v1.0",
				contact = @Contact(
						name = "Konin Aka",
						email = "koninlearns@gmail.com",
						url ="https://github.com/konin84/smartbanking"),
				license = @License(
						name= "Digital IT",
						url="https://github.com/konin84"
						)  
					),		
				externalDocs = @ExternalDocumentation(
					description = "This id the Smart Banking App developed by Aka Konin Documentation",
					url ="https://github.com/konin84/smartbanking") 
)

public class BankappApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankappApplication.class, args);
	}

}
