package com.eAssess.evaluation_service.feign;

import com.eAssess.evaluation_service.Model.CertificateRequest;
import com.eAssess.evaluation_service.Model.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "CERTIFICATE-SERVICE")
public interface CertificateServiceClient {

    @PostMapping("/api/certificate/generate")
    ResponseEntity<?> generateCertificate(@RequestBody CertificateRequest request);
}