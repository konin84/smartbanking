package com.digitalpartner.bankingapp.emailmanagement.service;

import java.io.UnsupportedEncodingException;

import com.digitalpartner.bankingapp.emailmanagement.dto.EmailDetails;

import jakarta.mail.MessagingException;

public interface EmailService {
	void sendEmailAlert(EmailDetails emailDetails);
	void sendEmailWithAttachment(EmailDetails emailDetails);
	void sendHtmlEmail(EmailDetails emailDetails) throws UnsupportedEncodingException, MessagingException; // For HTML content
}
