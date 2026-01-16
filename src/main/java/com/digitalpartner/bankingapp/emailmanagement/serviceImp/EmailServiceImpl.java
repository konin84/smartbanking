package com.digitalpartner.bankingapp.emailmanagement.serviceImp;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.digitalpartner.bankingapp.emailmanagement.dto.EmailDetails;
import com.digitalpartner.bankingapp.emailmanagement.service.EmailService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

	@Autowired
	private JavaMailSender javaMailSender;
	
	@Value("${spring.mail.username}")
	private String senderEmeil;

	@Override
	public void sendEmailAlert(EmailDetails emailDetails) {
		try {
			SimpleMailMessage mailMessage = new SimpleMailMessage(); 
			mailMessage.setFrom(senderEmeil);
			mailMessage.setTo(emailDetails.getRecipient());
			mailMessage.setText(emailDetails.getMessageBody());
			mailMessage.setSubject(emailDetails.getSubject()); 	
			javaMailSender.send(mailMessage);
//			System.out.println("Mail sent successfully!");
		} catch (MailException e) {
			throw new RuntimeException(e);
		}	
	}
	
	
	@Override
	public void sendEmailWithAttachment(EmailDetails emailDetails) {
		// TODO Auto-generated method stub
		
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper mimeMessageHelper;
		try {
			mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
			mimeMessageHelper.setFrom(senderEmeil);
			mimeMessageHelper.setTo(emailDetails.getRecipient());
			mimeMessageHelper.setText(emailDetails.getMessageBody());
			mimeMessageHelper.setSubject(emailDetails.getSubject()); 
			//Getting the file
			FileSystemResource file =  new FileSystemResource(new File(emailDetails.getAttachment()));
			mimeMessageHelper.addAttachment(Objects.requireNonNull(file.getFilename()), file);
			javaMailSender.send(mimeMessage);
			log.info(file.getFilename()+ " has been sent to the client with email " + emailDetails.getRecipient());
		} catch (MessagingException e) {
			throw new RuntimeException(e);
		}	
		
	}


	// THIS IS THE NEW METHOD FOR SENDING HTML EMAILS
	
	@Async
	@Retryable(
	    value = MailSendException.class,
	    maxAttempts = 3,
	    backoff = @Backoff(delay = 2000)
	)
	@Override
	// Add MessagingException to the method signature
	public void sendHtmlEmail(EmailDetails emailDetails) throws UnsupportedEncodingException, MessagingException {
	    MimeMessage mimeMessage = javaMailSender.createMimeMessage();

	    // Use MimeMessageHelper to create an email with HTML content
	    MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, "utf-8");

	    mimeMessageHelper.setFrom(senderEmeil, "Our Smatter Banking System");
	    mimeMessageHelper.setTo(emailDetails.getRecipient());
	    mimeMessageHelper.setSubject(emailDetails.getSubject());
	    mimeMessageHelper.setText(emailDetails.getMessageBody(), true);

	    javaMailSender.send(mimeMessage);
	}
}


