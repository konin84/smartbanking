package com.digitalpartner.bankingapp.services.Impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.digitalpartner.bankingapp.dto.AccountInfo;
import com.digitalpartner.bankingapp.dto.BankResponse;
import com.digitalpartner.bankingapp.dto.TransactionStatementDTO;
import com.digitalpartner.bankingapp.dto.TransactionsRequest;
import com.digitalpartner.bankingapp.emailmanagement.dto.EmailDetails;
import com.digitalpartner.bankingapp.emailmanagement.service.EmailService;
import com.digitalpartner.bankingapp.entities.Client;
import com.digitalpartner.bankingapp.entities.EStatus;
import com.digitalpartner.bankingapp.entities.Transactions;
import com.digitalpartner.bankingapp.repositories.ClientRepository;
import com.digitalpartner.bankingapp.repositories.TransactionsRepository;
import com.digitalpartner.bankingapp.services.AccountFraudService;
import com.digitalpartner.bankingapp.services.BankStatment;
import com.digitalpartner.bankingapp.services.TransactionsService;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.transaction.Transactional;

@Component
public class BankStatementImpl implements BankStatment {

  
    @Autowired
    private ClientRepository clientRepository;
    
    @Autowired AccountFraudService accountFraudService;
    @Autowired TransactionsService transactionsService;
    @Autowired TransactionsRepository transactionsRepository;

    @Autowired
    private EmailService emailService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    // ------------------ Generate statement using repository ------------------
    @Override
    public List<Transactions> generateBankStatement(String accountNumber, LocalDate startDate, LocalDate endDate) {
        // Fetch transactions between dates for this account
        return transactionsService.getTransactionsForAccount(accountNumber, startDate, endDate);
    }

    @Override
    @Transactional
    public BankResponse generateAndSendStatement(List<Transactions> transactions, LocalDate start, LocalDate end) {
        if (transactions.isEmpty()) {
            return BankResponse.builder()
                    .responseCode("EMPTY_TRANSACTIONS")
                    .responseMessage("No transactions found for the requested period")
                    .accountInfo(null)
                    .build();
        }

        String accountNumber = transactions.get(0).getAccountNumber();

        // 1️⃣ Fetch client safely
        Optional<Client> clientOpt = clientRepository.findByAccountNumber(accountNumber);
        if (clientOpt.isEmpty()) {
            return BankResponse.builder()
                    .responseCode("ACCOUNT_NOT_FOUND")
                    .responseMessage("No client found for account " + accountNumber)
                    .accountInfo(null)
                    .build();
        }
        Client client = clientOpt.get();

        // 2️⃣ Check for fraud/blocked accounts
        if (client.getStatus() == EStatus.BLOCKED || client.getStatus() == EStatus.FRAUD) {
            accountFraudService.logEnquiry(accountNumber, "Statement request blocked due to account status");
            return BankResponse.builder()
                    .responseCode("ACCOUNT_RESTRICTED")
                    .responseMessage("Cannot send statement: account blocked or flagged for fraud")
                    .accountInfo(null)
                    .build();
        }

        try {
            // 3️⃣ Generate PDF (returns byte[])
            byte[] pdfBytes = generatePdf(transactions, start, end, accountNumber);

            // 4️⃣ Save PDF to disk
            File folder = new File("statements/");
            if (!folder.exists()) folder.mkdirs();

            File savedFile = new File(folder, "BankStatement_" + accountNumber + ".pdf");
            Files.write(savedFile.toPath(), pdfBytes);

            // 5️⃣ Send email with attachment
            EmailDetails emailDetails = EmailDetails.builder()
                    .recipient(client.getEmail())
                    .subject("Your Bank Statement")
                    .messageBody("Dear " + client.getFirstName() + ",\n\nPlease find attached your bank statement.")
                    .attachment(savedFile.getAbsolutePath())
                    .build();

            emailService.sendEmailWithAttachment(emailDetails);

            // 6️⃣ Audit: save statement generation as a transaction
            transactionsService.saveTransaction(
                    TransactionsRequest.builder()
                            .accountNumber(accountNumber)
                            .amount(BigDecimal.ZERO) // no money movement
                            .transactionType("STATEMENT_GENERATION")
                            .build()
            );

            // 7️⃣ Return success response
            return BankResponse.builder()
                    .responseCode("STATEMENT_SENT")
                    .responseMessage("Bank statement generated and sent successfully")
                    .accountInfo(AccountInfo.builder()
                            .accountNumber(accountNumber)
                            .accountName(client.getFirstName() + " " + client.getLastName())
                            .accountBalance(client.getAccountBalance())
                            .build())
                    .build();

        } catch (IOException | DocumentException e) {
            e.printStackTrace();
            return BankResponse.builder()
                    .responseCode("ERROR_GENERATING_STATEMENT")
                    .responseMessage("Failed to generate or send bank statement: " + e.getMessage())
                    .accountInfo(null)
                    .build();
        }
    }

    // ---------------- PDF Generation ----------------
    private byte[] generatePdf(List<Transactions> transactions, LocalDate start, LocalDate end, String accountNumber)
            throws DocumentException, IOException {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, out);

        // Footer
        writer.setPageEvent(new PdfPageEventHelper() {
            @Override
            public void onEndPage(PdfWriter writer, Document document) {
                ColumnText.showTextAligned(writer.getDirectContent(),
                        Element.ALIGN_CENTER,
                        new Phrase("Smart Banking - Page " + writer.getPageNumber()),
                        (document.right() + document.left()) / 2,
                        document.bottom() - 10, 0);
            }
        });

        document.open();

        // Header/logo
        try {
            Image logo = Image.getInstance("src/main/resources/static/logo.jpg"); // adjust path
            logo.scaleToFit(100, 50);
            document.add(logo);
        } catch (Exception e) {
            System.out.println("Logo not found, skipping");
        }

        document.add(new Paragraph("SMART BANKING", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
        document.add(new Paragraph("Bank Statement"));
        document.add(new Paragraph("Account: " + accountNumber));
        document.add(new Paragraph("Period: " + start + " to " + end));
        document.add(new Paragraph("\n"));

        // Get opening balance
        Optional<Client> clientOpt = clientRepository.findByAccountNumber(accountNumber);
        Client client = clientOpt.get();
        BigDecimal runningBalance = client.getAccountBalance();

//        document.add(new Paragraph("Opening Balance: " + runningBalance));
        document.add(new Paragraph("\n"));

        // Transaction table
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new int[]{2, 3, 2, 2, 2});

        Stream.of("Date", "Type", "Credit", "Debit", "Balance")
                .forEach(headerTitle -> {
                    PdfPCell header = new PdfPCell();
                    header.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    header.setPhrase(new Phrase(headerTitle, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                    header.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(header);
                });

        for (Transactions t : transactions) {
            table.addCell(t.getCreatedAt().toString());

            String type = t.getTransactionType() != null ? t.getTransactionType().trim().toUpperCase() : "UNKNOWN";
            table.addCell(type);

            BigDecimal amt = t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO;
            BigDecimal credit = BigDecimal.ZERO;
            BigDecimal debit = BigDecimal.ZERO;

            if ("CREDIT".equals(type) || ("TRANSFERT".equals(type) && amt.signum() > 0)) credit = amt;
            if ("DEBIT".equals(type) || ("TRANSFERT".equals(type) && amt.signum() < 0)) debit = amt.abs();

            PdfPCell creditCell = new PdfPCell(new Phrase(credit.toPlainString()));
            PdfPCell debitCell = new PdfPCell(new Phrase(debit.toPlainString()));
            PdfPCell balanceCell = new PdfPCell(new Phrase(runningBalance.toPlainString()));

            if (credit.compareTo(BigDecimal.ZERO) > 0) creditCell.setBackgroundColor(BaseColor.GREEN);
            if (debit.compareTo(BigDecimal.ZERO) > 0) debitCell.setBackgroundColor(BaseColor.RED);

            creditCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            debitCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            balanceCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

            table.addCell(creditCell);
            table.addCell(debitCell);
            table.addCell(balanceCell);
        }

        document.add(table);

        document.add(new Paragraph("\nClosing Balance: " + runningBalance));
        document.close();

        return out.toByteArray();
}

	@Override
	public List<TransactionStatementDTO> generateClientBankStatement(String accountNumber, LocalDate startDate, LocalDate endDate) 
	{
		
		// Fetch transactions within the date range
        List<Transactions> transactions = transactionsRepository.findByAccountNumberAndCreatedAtBetween(accountNumber, startDate, endDate);

        // Sort by date (optional, just in case)
        transactions.sort(Comparator.comparing(Transactions::getCreatedAt));

        BigDecimal runningBalance = BigDecimal.ZERO; // Optional: calculate running balance

        List<TransactionStatementDTO> statement = new ArrayList<>();
        for (Transactions tx : transactions) {
            if (tx.getTransactionType().equalsIgnoreCase("DEBIT")) {
                runningBalance = runningBalance.subtract(tx.getAmount());
            } else {
                runningBalance = runningBalance.add(tx.getAmount());
            }

            statement.add(TransactionStatementDTO.builder()
                    .date(tx.getCreatedAt())
                    .type(tx.getTransactionType())
                    .amount(tx.getAmount())
                    .balanceAfterTransaction(runningBalance)
                    .status(tx.getStatus())
                    .build());
        }

        return statement;
    }





}

