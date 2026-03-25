package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.request.PaymentRequest;
import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.PaymentResponse;
import com.ITP_IT_35.backend.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Payment management endpoints.
 *
 * POST /api/v1/payments/{appointmentId}/pay       — online payment (ADMIN / PATIENT / STAFF)
 * POST /api/v1/payments/{appointmentId}/cash      — cash payment (ADMIN / STAFF)
 * GET  /api/v1/payments/{appointmentId}           — get payment by appointment (ADMIN / PATIENT / STAFF)
 * GET  /api/v1/payments                           — get all payments (ADMIN)
 */
@Slf4j
@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * POST /api/v1/payments/{appointmentId}/pay
     * Process an online (card/online) payment for an appointment.
     * Body: { amount, paymentMethod, transactionRef? }
     */
    @PostMapping("/{appointmentId}/pay")
    @PreAuthorize("hasAnyRole('ADMIN', 'PATIENT', 'STAFF')")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @PathVariable UUID appointmentId,
            @RequestBody PaymentRequest request) {

        log.info("Processing payment for appointment {}", appointmentId);
        PaymentResponse payment = paymentService.processPayment(appointmentId, request);
        return ResponseEntity.ok(ApiResponse.ok("Payment processed successfully", payment));
    }

    /**
     * POST /api/v1/payments/{appointmentId}/cash
     * Record a cash payment at the counter.
     * Body: { "amount": 1500.00 }
     */
    @PostMapping("/{appointmentId}/cash")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<PaymentResponse>> processCash(
            @PathVariable UUID appointmentId,
            @RequestBody Map<String, Object> body) {

        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        log.info("Recording cash payment for appointment {}: {}", appointmentId, amount);
        PaymentResponse payment = paymentService.processCash(appointmentId, amount);
        return ResponseEntity.ok(ApiResponse.ok("Cash payment recorded", payment));
    }

    /**
     * GET /api/v1/payments/{appointmentId}
     * Get the payment record for a specific appointment.
     */
    @GetMapping("/{appointmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PATIENT', 'STAFF', 'DOCTOR')")
    public ResponseEntity<ApiResponse<PaymentResponse>> getByAppointment(
            @PathVariable UUID appointmentId) {
        return ResponseEntity.ok(ApiResponse.ok("Payment fetched",
                paymentService.getByAppointment(appointmentId)));
    }

    /**
     * GET /api/v1/payments
     * List all payments. Admin only.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Payments fetched", paymentService.getAll()));
    }
}
