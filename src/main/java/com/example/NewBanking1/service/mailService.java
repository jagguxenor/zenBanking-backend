package com.example.NewBanking1.service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.example.NewBanking1.entity.TransactionEntity;
import com.example.NewBanking1.entity.newBankingEntity;
import com.example.NewBanking1.repository.TransactionRepository;
import com.example.NewBanking1.repository.newBankingRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.mail.internet.MimeMessage;

@Service
public class mailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private newBankingRepository repo;
    
    @Autowired
    private TransactionRepository txnRepo;

    private static final String FROM = "mandadijagadeesh13@gmail.com";
    private static final String BANK_NAME = "Zen Bank";
    private static final String FRAUD_NUMBER = "1930";

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ================= COMMON HELPERS =================

    private int generateOtp() {
        return 100000 + new Random().nextInt(900000);
    }

    private String today() {
        return LocalDate.now().format(DATE_FMT);
    }

    private String format(double value) {
        return String.format("%.2f", value);
    }
    private String maskedAccount(Long accountId) {
        if (accountId == null) {
            return "XXXXX";
        }

        String acc = String.valueOf(accountId);

        if (acc.length() <= 5) {
            return "XXXXX" + acc;
        }

        return "XXXXX" + acc.substring(acc.length() - 5);
    }


    private void sendMail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setFrom(FROM);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    
    public void sendWelcomeMail(newBankingEntity user) {

        String body =
            "Dear " + user.getName() + ",\n\n" +
            "Welcome to Zen Bank!\n\n" +
            "Your account has been successfully created on " +
            LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
            ".\n\n" +
            "We’re excited to have you with us.\n" +
            "For any suspicious activity, dial 1930 immediately.\n\n" +
            "Warm regards,\n" +
            "Zen Bank";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Welcome to Zen Bank");
        message.setText(body);
        message.setFrom("no-reply@zenbank.com");

        mailSender.send(message);
    }

    // ================= OTP MAIL =================

    public void sendOtpToUser(Long userId) {

        newBankingEntity user = repo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int otp = generateOtp();
        user.setOtp(otp);
        repo.save(user);

        String body =
                "Your OTP is: " + otp +
                "\nValid for 5 minutes." +
                "\nIf not requested by you, dial " +
                FRAUD_NUMBER + " immediately - " + BANK_NAME;

        sendMail(user.getEmail(), "OTP Verification", body);
    }

    // ================= TRANSACTION TEMPLATE =================

    private String transactionMessage(String type,
                                      newBankingEntity user,
                                      double amount) {

        return "An amount of INR " + format(amount) +
               " has been " + type +
               " to your account " + maskedAccount(user.getId()) +
               " on " + today() +
               ". Total Avail.bal INR " + format(user.getBalance()) +
               ". Dial " + FRAUD_NUMBER +
               " to report cyber fraud - " + BANK_NAME;
    }

    // ================= DEPOSIT =================

    public void sendDepositMail(newBankingEntity user, double amount) {
        sendMail(
            user.getEmail(),
            "Transaction Alert",
            transactionMessage("CREDITED", user, amount)
        );
    }

    // ================= WITHDRAW =================

    public void sendWithdrawMail(newBankingEntity user, double amount) {
        sendMail(
            user.getEmail(),
            "Transaction Alert",
            transactionMessage("DEBITED", user, amount)
        );
    }

    // ================= PIN SET =================

    public void sendPinSetMail(newBankingEntity user) {

        String body =
            "Your transaction PIN has been successfully SET for account " +
            maskedAccount(user.getId()) +
            " on " + today() +
            ". If not initiated by you, dial " +
            FRAUD_NUMBER + " immediately - " + BANK_NAME;

        sendMail(user.getEmail(), "Security Alert", body);
    }

    // ================= TRANSFER (SENDER) =================

    public void sendTransferDebitMail(newBankingEntity sender,
                                      newBankingEntity receiver,
                                      double amount) {

        sendMail(
            sender.getEmail(),
            "Transaction Alert",
            transactionMessage("DEBITED", sender, amount)
        );
    }

    // ================= TRANSFER (RECEIVER) =================

    public void sendTransferCreditMail(newBankingEntity receiver,
                                       newBankingEntity sender,
                                       double amount) {

        sendMail(
            receiver.getEmail(),
            "Transaction Alert",
            transactionMessage("CREDITED", receiver, amount)
        );
    }


    public void sendMiniStatementPdf(newBankingEntity user) {

        List<TransactionEntity> txns =
                txnRepo.findByAccountIdOrderByTxnTimeDesc(user.getId());

        if (txns.isEmpty()) {
            throw new RuntimeException("No transactions found");
        }

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

            document.add(new Paragraph("Zen Bank - Mini Statement", titleFont));
            document.add(new Paragraph("Account: " + maskedAccount(user.getId())));
            document.add(new Paragraph("Generated on: " + LocalDateTime.now()));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);

            table.addCell(new Phrase("Date", headerFont));
            table.addCell(new Phrase("Time", headerFont));
            table.addCell(new Phrase("Type", headerFont));
            table.addCell(new Phrase("Amount", headerFont));
            table.addCell(new Phrase("Balance", headerFont));
            table.addCell(new Phrase("Remarks", headerFont));

            DateTimeFormatter dateFmt =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFmt =
                    DateTimeFormatter.ofPattern("HH:mm:ss");

            for (TransactionEntity t : txns) {
                table.addCell(new Phrase(
                        t.getTxnTime().toLocalDate().format(dateFmt), bodyFont));
                table.addCell(new Phrase(
                        t.getTxnTime().toLocalTime().format(timeFmt), bodyFont));
                table.addCell(new Phrase(t.getType(), bodyFont));
                table.addCell(new Phrase(String.format("%.2f", t.getAmount()), bodyFont));
                table.addCell(new Phrase(String.format("%.2f", t.getBalanceAfter()), bodyFont));
                table.addCell(new Phrase(t.getRemarks(), bodyFont));
            }

            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph(
                "Dial 1930 to report cyber fraud – Zen Bank",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)
            ));

            document.close();

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setTo(user.getEmail());
            helper.setSubject("Mini Statement - Zen Bank");
            helper.setText(
                    "Dear " + user.getUserName() +
                    ",\n\nPlease find attached your mini statement.\n\nZen Bank"
            );

            helper.addAttachment(
                    "MiniStatement.pdf",
                    new ByteArrayResource(out.toByteArray())
            );

            helper.setFrom("no-reply@zenbank.com");
            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send mini statement PDF", e);
        }
    }

    public void sendCibilPdfMail(newBankingEntity user, byte[] pdf) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setTo(user.getEmail());
            helper.setFrom("no-reply@zenbank.com");
            helper.setSubject("Your CIBIL Score & Loan Eligibility Report");

            helper.setText(
                    "Dear " + user.getName() + ",\n\n" +
                    "Please find attached your CIBIL score and loan eligibility report.\n\n" +
                    "Regards,\nZen Bank"
            );

            helper.addAttachment(
                    "CIBIL_Report.pdf",
                    new ByteArrayResource(pdf)
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send CIBIL mail", e);
        }
    }


}
