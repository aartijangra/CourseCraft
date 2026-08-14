package com.eAssess.payment_service.controller;

import com.eAssess.payment_service.Util.JwtUtil;
import com.eAssess.payment_service.service.StripeService;
import com.eAssess.payment_service.dto.ProductRequest;
import com.eAssess.payment_service.dto.StripeResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final StripeService stripeService;

    @Autowired
    JwtUtil jwtUtil;

    public PaymentController(StripeService stripeService) {
        this.stripeService = stripeService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<StripeResponse> checkoutProducts(@RequestBody ProductRequest productRequest) {
        StripeResponse stripeResponse = stripeService.checkoutProducts(productRequest);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(stripeResponse);
    }

    @PostMapping("/confirm")
    public ResponseEntity<String> confirmPayment(@RequestParam String userId, @RequestParam String examId) {

        if (stripeService.hasUserPaidForExam(userId, examId)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Payment already confirmed for this assessment.");
        }

        boolean status = stripeService.confirmPayment(userId, examId);
        return ResponseEntity.ok(status ? "Payment confirmed" : "Payment failed");
    }

    @GetMapping("/verify")
    public ResponseEntity<Boolean> verifyPayment(@RequestParam String examId,
                                                 @RequestParam String userId,
                                                 @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // Remove "Bearer "
        boolean isAdmin = jwtUtil.isAdmin(token);

        if (isAdmin) {
            return ResponseEntity.ok(true); // Admin bypass
        }

        boolean hasPaid = stripeService.hasUserPaidForExam(userId, examId);
        return ResponseEntity.ok(hasPaid);
    }

    @GetMapping("/success")
    public String successPage() {
        return "success";
    }

    @GetMapping("/cancel")
    public String cancelPage() {
        return "cancel";
    }
}