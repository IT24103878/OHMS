package com.ITP_IT_35.backend.dto.response;

import com.ITP_IT_35.backend.entity.enums.PaymentMethodType;
import com.ITP_IT_35.backend.entity.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentResponse {
    private UUID              paymentId;
    private UUID              appointmentId;
    private BigDecimal        amount;
    private PaymentStatus     status;
    private PaymentMethodType paymentMethod;
    private String            transactionRef;
    private OffsetDateTime    paidAt;
    private OffsetDateTime    createdAt;
    // Patient quick info
    private String            patientName;
    private String            patientEmail;
    // Session quick info
    private java.time.LocalDate sessionDate;
    private String            doctorName;
}
