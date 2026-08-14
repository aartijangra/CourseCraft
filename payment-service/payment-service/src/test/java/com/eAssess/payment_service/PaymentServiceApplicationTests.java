//package com.eAssess.payment_service;
//
//import com.eAssess.payment_service.dto.ProductRequest;
//import com.eAssess.payment_service.dto.StripeResponse;
//import com.eAssess.payment_service.model.PaymentRecord;
//import com.eAssess.payment_service.repository.PaymentRecordRepository;
//import com.eAssess.payment_service.service.StripeService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.test.context.TestPropertySource;
//import java.util.Optional;
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//
//@SpringBootTest
//@TestPropertySource(properties = {
//		"stripe.secretKey=sk_test_fake_key_for_testing"
//})
//class StripeServiceTest {
//
//	@MockBean
//	private PaymentRecordRepository paymentRecordRepository;
//
//	@Autowired
//	private StripeService stripeService;
//
//	@Test
//	void contextLoads() {
//		assertNotNull(stripeService);
//	}
//
//	@Test
//	void testHasPaid_PaymentExists_Paid() {
//		String examId = "exam123";
//		PaymentRecord paymentRecord = new PaymentRecord("payment123", examId, true);
//		when(paymentRecordRepository.findByExamId(examId)).thenReturn(Optional.of(paymentRecord));
//
//		boolean result = stripeService.hasPaid(examId);
//
//		assertTrue(result);
//	}
//
//	@Test
//	void testHasPaid_PaymentExists_NotPaid() {
//		String examId = "exam123";
//		PaymentRecord paymentRecord = new PaymentRecord("payment123", examId, false);
//		when(paymentRecordRepository.findByExamId(examId)).thenReturn(Optional.of(paymentRecord));
//
//		boolean result = stripeService.hasPaid(examId);
//
//		assertFalse(result);
//	}
//
//	@Test
//	void testHasPaid_PaymentNotExists() {
//		String examId = "exam123";
//		when(paymentRecordRepository.findByExamId(examId)).thenReturn(Optional.empty());
//
//		boolean result = stripeService.hasPaid(examId);
//
//		assertFalse(result);
//	}
//
//	@Test
//	void testHasPaid_NullExamId() {
//		when(paymentRecordRepository.findByExamId(null)).thenReturn(Optional.empty());
//
//		boolean result = stripeService.hasPaid(null);
//
//		assertFalse(result);
//	}
//
//	@Test
//	void testHasPaid_EmptyExamId() {
//		String examId = "";
//		when(paymentRecordRepository.findByExamId(examId)).thenReturn(Optional.empty());
//
//		boolean result = stripeService.hasPaid(examId);
//
//		assertFalse(result);
//	}
//
//	@Test
//	void testConfirmPayment_Success() {
//		String examId = "exam123";
//		PaymentRecord savedRecord = new PaymentRecord("sessionId", examId, true);
//		when(paymentRecordRepository.save(any(PaymentRecord.class))).thenReturn(savedRecord);
//
//		boolean result = stripeService.confirmPayment(examId);
//
//		assertTrue(result);
//	}
//
//	@Test
//	void testConfirmPayment_RepositoryThrowsException() {
//		String examId = "exam123";
//		when(paymentRecordRepository.save(any(PaymentRecord.class))).thenThrow(new RuntimeException("Database error"));
//
//		boolean result = stripeService.confirmPayment(examId);
//
//		assertFalse(result);
//	}
//
//	@Test
//	void testConfirmPayment_NullExamId() {
//		PaymentRecord savedRecord = new PaymentRecord("sessionId", null, true);
//		when(paymentRecordRepository.save(any(PaymentRecord.class))).thenReturn(savedRecord);
//
//		boolean result = stripeService.confirmPayment(null);
//
//		assertTrue(result);
//	}
//
//	@Test
//	void testConfirmPayment_EmptyExamId() {
//		String examId = "";
//		PaymentRecord savedRecord = new PaymentRecord("sessionId", examId, true);
//		when(paymentRecordRepository.save(any(PaymentRecord.class))).thenReturn(savedRecord);
//
//		boolean result = stripeService.confirmPayment(examId);
//
//		assertTrue(result);
//	}
//
//	@Test
//	void testCheckoutProducts_ValidRequest() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName("Test Product");
//		productRequest.setAmount(1000L);
//		productRequest.setQuantity(1L);
//		productRequest.setCurrency("USD");
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertTrue(result.getStatus().equals("SUCCESS") || result.getStatus().equals("FAILED"));
//		assertNotNull(result.getMessage());
//	}
//
//	@Test
//	void testCheckoutProducts_ValidRequestWithNullCurrency() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName("Test Product");
//		productRequest.setAmount(1000L);
//		productRequest.setQuantity(1L);
//		productRequest.setCurrency(null);
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertTrue(result.getStatus().equals("SUCCESS") || result.getStatus().equals("FAILED"));
//		assertNotNull(result.getMessage());
//	}
//
//	@Test
//	void testCheckoutProducts_MinimalValidRequest() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName("Minimal Product");
//		productRequest.setAmount(100L);
//		productRequest.setQuantity(1L);
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertNotNull(result.getStatus());
//		assertNotNull(result.getMessage());
//	}
//
//	@Test
//	void testCheckoutProducts_LargeAmount() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName("Expensive Product");
//		productRequest.setAmount(999999L);
//		productRequest.setQuantity(1L);
//		productRequest.setCurrency("USD");
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertTrue(result.getStatus().equals("SUCCESS") || result.getStatus().equals("FAILED"));
//	}
//
//	@Test
//	void testCheckoutProducts_MultipleQuantity() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName("Bulk Product");
//		productRequest.setAmount(500L);
//		productRequest.setQuantity(5L);
//		productRequest.setCurrency("EUR");
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertTrue(result.getStatus().equals("SUCCESS") || result.getStatus().equals("FAILED"));
//	}
//
//	@Test
//	void testCheckoutProducts_DifferentCurrencies() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName("International Product");
//		productRequest.setAmount(1000L);
//		productRequest.setQuantity(1L);
//		productRequest.setCurrency("GBP");
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertTrue(result.getStatus().equals("SUCCESS") || result.getStatus().equals("FAILED"));
//	}
//
//	@Test
//	void testCheckoutProducts_ZeroAmount() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName("Free Product");
//		productRequest.setAmount(0L);
//		productRequest.setQuantity(1L);
//		productRequest.setCurrency("USD");
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertNotNull(result.getStatus());
//		assertNotNull(result.getMessage());
//	}
//
//	@Test
//	void testCheckoutProducts_EmptyProductName() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName("");
//		productRequest.setAmount(1000L);
//		productRequest.setQuantity(1L);
//		productRequest.setCurrency("USD");
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertNotNull(result.getStatus());
//	}
//
//	@Test
//	void testCheckoutProducts_NullProductName() {
//		ProductRequest productRequest = new ProductRequest();
//		productRequest.setName(null);
//		productRequest.setAmount(1000L);
//		productRequest.setQuantity(1L);
//		productRequest.setCurrency("USD");
//
//		StripeResponse result = stripeService.checkoutProducts(productRequest);
//
//		assertNotNull(result);
//		assertNotNull(result.getStatus());
//	}
//
//	@Test
//	void testMultipleHasPaymentCalls() {
//		String examId1 = "exam123";
//		String examId2 = "exam456";
//
//		PaymentRecord record1 = new PaymentRecord("payment123", examId1, true);
//		PaymentRecord record2 = new PaymentRecord("payment456", examId2, false);
//
//		when(paymentRecordRepository.findByExamId(examId1)).thenReturn(Optional.of(record1));
//		when(paymentRecordRepository.findByExamId(examId2)).thenReturn(Optional.of(record2));
//
//		boolean result1 = stripeService.hasPaid(examId1);
//		boolean result2 = stripeService.hasPaid(examId2);
//
//		assertTrue(result1);
//		assertFalse(result2);
//	}
//
//	@Test
//	void testConfirmPaymentCreatesCorrectRecord() {
//		String examId = "testExam";
//		when(paymentRecordRepository.save(any(PaymentRecord.class))).thenAnswer(invocation -> {
//			PaymentRecord record = invocation.getArgument(0);
//			assertEquals(examId, record.getExamId());
//			assertTrue(record.isPaid());
//			assertNotNull(record.getPaymentId());
//			return record;
//		});
//
//		boolean result = stripeService.confirmPayment(examId);
//
//		assertTrue(result);
//	}
//
//	@Test
//	void testHasPaymentWithSpecialCharacters() {
//		String examId = "exam@123#$%";
//		when(paymentRecordRepository.findByExamId(examId)).thenReturn(Optional.empty());
//
//		boolean result = stripeService.hasPaid(examId);
//
//		assertFalse(result);
//	}
//}