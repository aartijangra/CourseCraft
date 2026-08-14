package com.eAssess.payment_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "payment_record",
        uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "examId"})
)
public class PaymentRecord {
    @Id
    private String paymentId;

    private String userId;
    private String examId;
    private boolean isPaid;
}