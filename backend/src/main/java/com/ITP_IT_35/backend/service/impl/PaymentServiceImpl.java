package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.request.PaymentRequest;
import com.ITP_IT_35.backend.dto.response.PaymentResponse;
import com.ITP_IT_35.backend.entity.Appointment;
import com.ITP_IT_35.backend.entity.Payment;
import com.ITP_IT_35.backend.entity.enums.PaymentMethodType;
import com.ITP_IT_35.backend.entity.enums.PaymentStatus;
import com.ITP_IT_35.backend.exception.BadRequestException;
import com.ITP_IT_35.backend.exception.ResourceNotFoundException;
import com.ITP_IT_35.backend.repository.AppointmentRepository;
import com.ITP_IT_35.backend.repository.PaymentRepository;
import com.ITP_IT_35.backend.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final AppointmentRepository appointmentRepository;
    private final PaymentRepository     paymentRepository;

    @Override
    @Transactional
    public PaymentResponse processPayment(UUID appointmentId, PaymentRequest request) {
        Appointment appt = findAppointment(appointmentId);
        Payment payment  = getOrCreate(appt);

        if (payment.getStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("Payment already completed for this appointment.");
        }

        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setTransactionRef(request.getTransactionRef());
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(OffsetDateTime.now());

        Payment saved = paymentRepository.save(payment);
        log.info("Payment processed [appointmentId={}, method={}, amount={}]",
                appointmentId, request.getPaymentMethod(), request.getAmount());
        return map(saved);
    }

    @Override
    @Transactional
    public PaymentResponse processCash(UUID appointmentId, BigDecimal amount) {
        Appointment appt = findAppointment(appointmentId);
        Payment payment  = getOrCreate(appt);

        if (payment.getStatus() == PaymentStatus.PAID || payment.getStatus() == PaymentStatus.CASH) {
            throw new BadRequestException("Payment already completed for this appointment.");
        }

        payment.setAmount(amount);
        payment.setPaymentMethod(PaymentMethodType.CASH);
        payment.setStatus(PaymentStatus.CASH);
        payment.setPaidAt(OffsetDateTime.now());

        Payment saved = paymentRepository.save(payment);
        log.info("Cash payment recorded [appointmentId={}, amount={}]", appointmentId, amount);
        return map(saved);
    }

    @Override
    public PaymentResponse getByAppointment(UUID appointmentId) {
        return paymentRepository.findByAppointmentAppointmentId(appointmentId)
                .map(this::map)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "appointmentId", appointmentId));
    }

    @Override
    public List<PaymentResponse> getAll() {
        return paymentRepository.findAll().stream().map(this::map).collect(Collectors.toList());
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Appointment findAppointment(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
    }

    private Payment getOrCreate(Appointment appt) {
        return paymentRepository.findByAppointmentAppointmentId(appt.getAppointmentId())
                .orElse(Payment.builder()
                        .appointment(appt)
                        .amount(BigDecimal.ZERO)
                        .status(PaymentStatus.PENDING)
                        .build());
    }

    private PaymentResponse map(Payment p) {
        Appointment a = p.getAppointment();
        return PaymentResponse.builder()
                .paymentId(p.getPaymentId()).appointmentId(a.getAppointmentId())
                .amount(p.getAmount()).status(p.getStatus()).paymentMethod(p.getPaymentMethod())
                .transactionRef(p.getTransactionRef()).paidAt(p.getPaidAt()).createdAt(p.getCreatedAt())
                .patientName(a.getPatient().getFullName()).patientEmail(a.getPatient().getEmail())
                .sessionDate(a.getSession().getDate()).doctorName(a.getSession().getDoctor().getFullName())
                .build();
    }
}
