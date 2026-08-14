package com.eAssess.payment_service.global;

public class UnauthorizedPaymentException extends RuntimeException {
    public UnauthorizedPaymentException(String message) {
        super(message);
    }
}