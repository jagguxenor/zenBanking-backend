package com.example.NewBanking1.service;

import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Service;

import com.example.NewBanking1.entity.newBankingEntity;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

@Service
public class PdfService {

    public byte[] generateCibilPdf(newBankingEntity user, boolean eligible) {

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);

            doc.open();

            doc.add(new Paragraph("Zen Bank - CIBIL Report"));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Customer Name : " + user.getUserName()));
            doc.add(new Paragraph("Account ID    : " + user.getId()));
            doc.add(new Paragraph("CIBIL Score   : " + user.getCibilScore()));
            doc.add(new Paragraph("Status        : " + user.getCibilStatus()));
            doc.add(new Paragraph(" "));

            if (eligible) {
                doc.add(new Paragraph(
                        "Loan Eligibility : ELIGIBLE"));
                doc.add(new Paragraph(
                        "CrediCard Eligibility : ELIGIBLE"));
            } else {
                doc.add(new Paragraph(
                        "Loan Eligibility : NOT ELIGIBLE"));
                doc.add(new Paragraph(
                        "CreditCard Eligibility :NOT ELIGIBLE"));
            }

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph(
                    "Note: Maintain healthy transactions to improve CIBIL score."));
            doc.add(new Paragraph(
                    "Dial 1930 to report cyber fraud - Zen Bank"));

            doc.close();

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed", e);
        }
    }
}
