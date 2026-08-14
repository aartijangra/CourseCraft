package com.eAssess.certificate_service.service;

import com.eAssess.certificate_service.model.Certificate;
import com.eAssess.certificate_service.model.CertificateRequest;
import com.eAssess.certificate_service.model.Response;
import com.eAssess.certificate_service.repository.CertificateRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CertificateService {

    @Autowired
    private CertificateRepository certificateRepository;

    @Value("${certificate.storage.location}")
    private String certificateStorageLocation;

    public ResponseEntity<Certificate> generateCertificate(CertificateRequest request) {
        // Checking if certificate already exists
        Optional<Certificate> existingCertificate = certificateRepository.findByExamIdAndUserId(
                request.getExamId(), request.getUserId());

        if (existingCertificate.isPresent()) {
            return new ResponseEntity<>(existingCertificate.get(), HttpStatus.OK);
        }

        if (!isAllAnswersCorrect(request.getResponses(), request.getCorrectAnswers())) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        try {
            File directory = new File(certificateStorageLocation);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            String fileName = "certificate_" + request.getUserId() + "_" + request.getExamId() + "_" +
                    UUID.randomUUID().toString() + ".pdf";
            String filePath = certificateStorageLocation + File.separator + fileName;

            createPDF(filePath, request.getUserName(), request.getExamTitle());

            Certificate certificate = new Certificate();
            certificate.setExamId(request.getExamId());
            certificate.setUserId(request.getUserId());
            certificate.setExamTitle(request.getExamTitle());
            certificate.setIssueDate(LocalDateTime.now());
            certificate.setCertificateFileName(fileName);
            certificate.setCertificateUrl("/api/certificate/download/" + fileName);

            Certificate savedCertificate = certificateRepository.save(certificate);
            return new ResponseEntity<>(savedCertificate, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<Certificate> getCertificate(Integer examId, Integer userId) {
        Optional<Certificate> certificate = certificateRepository.findByExamIdAndUserId(examId, userId);
        return certificate.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    private boolean isAllAnswersCorrect(List<Response> responses, List<Integer> correctAnswers) {
        if (responses == null || responses.isEmpty() || correctAnswers == null || correctAnswers.isEmpty()) {
            return false;
        }

        return responses.size() == correctAnswers.size();
    }

    private void createPDF(String filePath, String userName, String examTitle) throws DocumentException, IOException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));

        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 16);

        Paragraph title = new Paragraph("CERTIFICATE OF ACHIEVEMENT", titleFont);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);

        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));

        Paragraph certificateText = new Paragraph("This is to certify that", normalFont);
        certificateText.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(certificateText);

        document.add(new Paragraph(" "));

        Paragraph userNamePara = new Paragraph(userName, titleFont);
        userNamePara.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(userNamePara);

        document.add(new Paragraph(" "));

        Paragraph completionText = new Paragraph("has successfully completed the exam", normalFont);
        completionText.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(completionText);

        document.add(new Paragraph(" "));

        Paragraph examTitlePara = new Paragraph("\"" + examTitle + "\"", titleFont);
        examTitlePara.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(examTitlePara);

        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));

        String currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
        Paragraph datePara = new Paragraph("Issued on: " + currentDate, normalFont);
        datePara.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(datePara);

        document.close();
    }
}