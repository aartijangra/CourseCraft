package com.eAssess.evaluation_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.eAssess.evaluation_service.dto.ProductRequest;
import com.eAssess.evaluation_service.dto.StripeResponse;

@FeignClient("PAYMENT-SERVICE")
public interface PaymentServiceClient {

    @PostMapping("/payment/checkout")
    ResponseEntity<StripeResponse> checkoutProducts(@RequestBody ProductRequest productRequest);

    @PostMapping("/payment/confirm")
    ResponseEntity<String> confirmPayment(@RequestParam String examId);

    @GetMapping("/payment/verify")
    ResponseEntity<Boolean> verifyPayment(@RequestParam String examId, @RequestParam String userId,@RequestHeader("Authorization") String token);
}