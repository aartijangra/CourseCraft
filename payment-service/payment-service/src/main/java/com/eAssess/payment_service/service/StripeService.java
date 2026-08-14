package com.eAssess.payment_service.service;

import com.eAssess.payment_service.FeignClent.AuthServiceClient;
import com.eAssess.payment_service.FeignClent.EvaluationServiceClient;
import com.eAssess.payment_service.global.InvalidRequestException;
import com.eAssess.payment_service.global.ResourceNotFoundException;
import com.eAssess.payment_service.model.PaymentRecord;
import com.eAssess.payment_service.repository.PaymentRecordRepository;
import com.eAssess.payment_service.dto.ProductRequest;
import com.eAssess.payment_service.dto.StripeResponse;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class StripeService {

    @Value("${stripe.secretKey}")
    private String secretKey;

    @Autowired
    private PaymentRecordRepository paymentRecordRepository;

    @Autowired
    private AuthServiceClient authClient;

    @Autowired
    private EvaluationServiceClient evaluationClient;

    private StringBuilder sessionId = new StringBuilder();

    public StripeResponse checkoutProducts(ProductRequest productRequest) {
        Stripe.apiKey = secretKey;

        if (!examExists(productRequest.getProductId())) {
            throw new ResourceNotFoundException("Exam not found in evaluation service.");
        }

        validateProductRequest(productRequest);

        boolean alreadyPaid = paymentRecordRepository.findByUserIdAndExamId(
                productRequest.getUserId(), productRequest.getProductId()
        ).map(PaymentRecord::isPaid).orElse(false);

        if (alreadyPaid) {
            return StripeResponse
                    .builder()
                    .status("FAILED")
                    .message("You have already paid for this exam.")
                    .build();
        }

        // PaymentIntent with the order amount and currency
        SessionCreateParams.LineItem.PriceData.ProductData productData =
                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName(productRequest.getName())
                        .build();

        // New line item with the above product data and associated price
        SessionCreateParams.LineItem.PriceData priceData =
                SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency(productRequest.getCurrency() != null ? productRequest.getCurrency() : "USD")
                        .setUnitAmount(productRequest.getAmount())
                        .setProductData(productData)
                        .build();

        // New line item with the above price data
        SessionCreateParams.LineItem lineItem =
                SessionCreateParams
                        .LineItem.builder()
                        .setQuantity(productRequest.getQuantity())
                        .setPriceData(priceData)
                        .build();

        // New session with the line items
        SessionCreateParams params =
                SessionCreateParams.builder()
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setSuccessUrl("http://localhost:8080/payment/success")
                        .setCancelUrl("http://localhost:8080/payment/cancel")
                        .addLineItem(lineItem)
                        .build();

        // Session
        Session session = null;
        try {
            session = Session.create(params);
            sessionId = new StringBuilder(session.getId());
        } catch (StripeException e) {
            System.out.println(e.getStripeError());
            return StripeResponse
                    .builder()
                    .status("FAILED")
                    .message("Payment session creation failed")
                    .build();
        }

        return StripeResponse
                .builder()
                .status("SUCCESS")
                .message("Payment session created")
                .sessionId(session.getId())
                .sessionUrl(session.getUrl())
                .build();
    }

    public boolean hasUserPaidForExam(String userId, String examId) {
        return paymentRecordRepository.findByUserIdAndExamId(userId, examId)
                .map(PaymentRecord::isPaid)
                .orElse(false);
    }


    public boolean confirmPayment(String userId, String examId) {

        if (!userExists(userId)) {
            throw new ResourceNotFoundException("User not found in auth service.");
        }

        if (!examExists(examId)) {
            throw new ResourceNotFoundException("Exam not found in evaluation service.");
        }

        String paymentId = sessionId.toString();
        PaymentRecord paymentRecord = new PaymentRecord(paymentId, userId, examId, true);

        try {
            paymentRecordRepository.save(paymentRecord);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean userExists(String userId) {
        try {
            authClient.getUserById(userId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean examExists(String title) {
        try {
            evaluationClient.getExamTitleById(title);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void validateProductRequest(ProductRequest request) {
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new InvalidRequestException("Amount is required and must be greater than 0.");
        }
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new InvalidRequestException("Quantity is required and must be greater than 0.");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new InvalidRequestException("Name is required.");
        }
        if (request.getCurrency() == null || request.getCurrency().isBlank()) {
            throw new InvalidRequestException("Currency is required.");
        }
        if (request.getProductId() == null || request.getProductId().isBlank()) {
            throw new InvalidRequestException("Product ID is required.");
        }
        if (request.getUserId() == null || request.getUserId().isBlank()) {
            throw new InvalidRequestException("User ID is required.");
        }
    }


}