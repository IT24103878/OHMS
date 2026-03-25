package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.request.AppointmentBookRequest;
import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.AppointmentResponse;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import com.ITP_IT_35.backend.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Appointment management endpoints.
 *
 * POST /api/v1/appointments               — book (ADMIN / PATIENT)
 * GET  /api/v1/appointments               — all (ADMIN)
 * GET  /api/v1/appointments/{id}          — single (ADMIN)
 * GET  /api/v1/appointments/session/{sid} — by session (ADMIN / DOCTOR)
 * PUT  /api/v1/appointments/{id}/status   — update status (ADMIN / DOCTOR)
 * PUT  /api/v1/appointments/{id}/confirm  — confirm (ADMIN / PATIENT)
 */
@Slf4j
@RestController
@RequestMapping("/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * POST /api/v1/appointments
     * Book an appointment directly (admin-side or manual booking).
     * For patient self-booking, use /api/v1/patients/me/appointments instead.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> book(
            @Valid @RequestBody AppointmentBookRequest request) {

        log.info("Admin booking appointment [patient={}, session={}]",
                request.getPatientId(), request.getSessionId());
        AppointmentResponse appt = appointmentService.book(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Appointment booked successfully", appt));
    }

    /**
     * GET /api/v1/appointments
     * List all appointments. Admin only.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Appointments fetched", appointmentService.getAll()));
    }

    /**
     * GET /api/v1/appointments/{appointmentId}
     * Get a single appointment by ID.
     */
    @GetMapping("/{appointmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'STAFF')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getById(
            @PathVariable UUID appointmentId) {
        return ResponseEntity.ok(ApiResponse.ok("Appointment fetched",
                appointmentService.getById(appointmentId)));
    }

    /**
     * GET /api/v1/appointments/session/{sessionId}
     * Returns all appointments for a given session (ordered by queue number).
     */
    @GetMapping("/session/{sessionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'STAFF')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getBySession(
            @PathVariable UUID sessionId) {
        return ResponseEntity.ok(ApiResponse.ok("Appointments fetched",
                appointmentService.getBySession(sessionId)));
    }

    /**
     * PUT /api/v1/appointments/{appointmentId}/status
     * Update the appointment status.
     * Body: { "status": "CONFIRMED" | "COMPLETED" | "CANCELLED" | "NO_SHOW" }
     */
    @PutMapping("/{appointmentId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'STAFF')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateStatus(
            @PathVariable UUID appointmentId,
            @RequestBody Map<String, String> body) {

        AppointmentStatus newStatus;
        try {
            newStatus = AppointmentStatus.valueOf(body.get("status").toUpperCase());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid appointment status: " + body.get("status")));
        }

        log.info("Updating appointment {} status to {}", appointmentId, newStatus);
        AppointmentResponse appt = appointmentService.updateStatus(appointmentId, newStatus);
        return ResponseEntity.ok(ApiResponse.ok("Appointment status updated", appt));
    }

    /**
     * PUT /api/v1/appointments/{appointmentId}/confirm
     * Confirm a booked appointment.
     */
    @PutMapping("/{appointmentId}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT', 'STAFF')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> confirm(
            @PathVariable UUID appointmentId) {
        AppointmentResponse appt = appointmentService.confirm(appointmentId);
        return ResponseEntity.ok(ApiResponse.ok("Appointment confirmed", appt));
    }
}
