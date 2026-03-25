package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.request.AppointmentBookRequest;
import com.ITP_IT_35.backend.dto.request.PatientRegistrationRequest;
import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.AppointmentResponse;
import com.ITP_IT_35.backend.dto.response.PatientResponse;
import com.ITP_IT_35.backend.dto.response.PrescriptionResponse;
import com.ITP_IT_35.backend.security.UserPrincipal;
import com.ITP_IT_35.backend.service.AppointmentService;
import com.ITP_IT_35.backend.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Patient self-service and admin patient management endpoints.
 * /api/v1/auth/patient/register — public (POST)
 * /api/v1/patients/**            — authenticated
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class PatientController {

    private final PatientService     patientService;
    private final AppointmentService appointmentService;

    // ── Self-registration (public) ────────────────────────────────────────────

    /**
     * POST /api/v1/auth/patient/register
     * Registers a new patient. The patient must have already created a
     * Supabase Auth account and provides the resulting supabaseUid.
     */
    @PostMapping("/v1/auth/patient/register")
    public ResponseEntity<ApiResponse<PatientResponse>> register(
            @Valid @RequestBody PatientRegistrationRequest request) {

        log.info("Patient registration request: email={}", request.getEmail());
        PatientResponse patient = patientService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Patient registered successfully", patient));
    }

    // ── Authenticated patient endpoints ───────────────────────────────────────

    /**
     * GET /api/v1/patients/me
     * Returns the authenticated patient's own profile.
     */
    @GetMapping("/v1/patients/me")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<PatientResponse>> getMe(
            @AuthenticationPrincipal UserPrincipal principal) {

        PatientResponse patient = patientService.getBySupabaseUid(principal.getSupabaseUid());
        return ResponseEntity.ok(ApiResponse.ok("Profile fetched", patient));
    }

    /**
     * PUT /api/v1/patients/me
     * Updates the authenticated patient's profile.
     */
    @PutMapping("/v1/patients/me")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<PatientResponse>> updateMe(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody PatientRegistrationRequest request) {

        PatientResponse patient = patientService.getBySupabaseUid(principal.getSupabaseUid());
        PatientResponse updated = patientService.update(patient.getPatientId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", updated));
    }

    /**
     * GET /api/v1/patients/me/appointments
     * Returns all appointments for the authenticated patient.
     */
    @GetMapping("/v1/patients/me/appointments")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getMyAppointments(
            @AuthenticationPrincipal UserPrincipal principal) {

        PatientResponse patient = patientService.getBySupabaseUid(principal.getSupabaseUid());
        List<AppointmentResponse> appointments = patientService.getAppointments(patient.getPatientId());
        return ResponseEntity.ok(ApiResponse.ok("Appointments fetched", appointments));
    }

    /**
     * POST /api/v1/patients/me/appointments
     * Book a new appointment for the authenticated patient.
     */
    @PostMapping("/v1/patients/me/appointments")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AppointmentBookRequest request) {

        PatientResponse patient = patientService.getBySupabaseUid(principal.getSupabaseUid());
        request.setPatientId(patient.getPatientId());
        AppointmentResponse appt = appointmentService.book(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Appointment booked successfully", appt));
    }

    /**
     * PUT /api/v1/patients/me/appointments/{appointmentId}/confirm
     * Confirm a booked appointment.
     */
    @PutMapping("/v1/patients/me/appointments/{appointmentId}/confirm")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> confirmAppointment(
            @PathVariable UUID appointmentId) {

        AppointmentResponse appt = patientService.confirmAppointment(appointmentId);
        return ResponseEntity.ok(ApiResponse.ok("Appointment confirmed", appt));
    }

    // ── Admin patient management ──────────────────────────────────────────────

    /**
     * GET /api/v1/patients
     * Admin: list all patients.
     */
    @GetMapping("/v1/patients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PatientResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Patients fetched", patientService.getAll()));
    }

    /**
     * GET /api/v1/patients/{patientId}
     * Admin: get patient by ID.
     */
    @GetMapping("/v1/patients/{patientId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PatientResponse>> getById(@PathVariable UUID patientId) {
        return ResponseEntity.ok(ApiResponse.ok("Patient fetched", patientService.getById(patientId)));
    }

    /**
     * GET /api/v1/patients/{patientId}/appointments
     * Admin: list all appointments for a given patient.
     */
    @GetMapping("/v1/patients/{patientId}/appointments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAppointments(
            @PathVariable UUID patientId) {
        return ResponseEntity.ok(ApiResponse.ok("Appointments fetched",
                patientService.getAppointments(patientId)));
    }

    /**
     * GET /api/v1/public/lookup/patient-email?email=...
     * Public: look up whether a patient email exists (used by chatbot / frontend).
     */
    @GetMapping("/v1/public/lookup/patient-email")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkPatientEmail(
            @RequestParam String email) {
        boolean exists = patientService.getAll().stream()
                .anyMatch(p -> p.getEmail().equalsIgnoreCase(email));
        return ResponseEntity.ok(ApiResponse.ok("Lookup complete", Map.of("exists", exists)));
    }
}
