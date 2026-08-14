package com.eAssess.payment_service.repository;

import com.eAssess.payment_service.model.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, String> {
    @Query("SELECT p FROM PaymentRecord p WHERE p.userId = :userId AND p.examId = :examId")
    Optional<PaymentRecord> findByUserIdAndExamId(@Param("userId") String userId, @Param("examId") String examId);

}