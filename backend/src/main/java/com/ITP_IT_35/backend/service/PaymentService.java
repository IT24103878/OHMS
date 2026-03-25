package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.request.PaymentRequest;
import com.ITP_IT_35.backend.dto.response.PaymentResponse;

import java.util.List;
import java.util.UUID;

public interface PaymentService {
    PaymentResponse processPayment(UUID appointmentId, PaymentRequest request);
    PaymentResponse processCash(UUID appointmentId, java.math.BigDecimal amount);
    PaymentResponse getByAppointment(UUID appointmentId);
    List<PaymentResponse> getAll();
}
