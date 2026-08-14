package com.eAssess.certificate_service.controller;

import com.eAssess.certificate_service.model.Certificate;
import com.eAssess.certificate_service.model.CertificateRequest;
import com.eAssess.certificate_service.service.CertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("api/certificate")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @Value("${certificate.storage.location}")
    private String certificateStorageLocation;

    @PostMapping("/generate")
    public ResponseEntity<Certificate> generateCertificate(@RequestBody CertificateRequest request) {
        return certificateService.generateCertificate(request);
    }

    @GetMapping("/{examId}/{userId}")
    public ResponseEntity<Certificate> getCertificate(
            @PathVariable Integer examId,
            @PathVariable Integer userId) {
        return certificateService.getCertificate(examId, userId);
    }

    @GetMapping("/download/{fileName:.+}")
    public ResponseEntity<Resource> downloadCertificate(@PathVariable String fileName) {
        Path path = Paths.get(certificateStorageLocation + File.separator + fileName);
        Resource resource = new FileSystemResource(path.toFile());

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(resource);
    }
}