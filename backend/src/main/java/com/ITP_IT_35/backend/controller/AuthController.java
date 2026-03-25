package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.request.DoctorRegistrationRequest;
import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.DoctorResponse;
import com.ITP_IT_35.backend.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Public authentication endpoints — no JWT required.
 *
 * Responsibilities:
 *   1. Doctor self-registration  →  POST /api/v1/auth/doctor/register
 *   2. NIC → email lookup        →  GET  /api/v1/public/lookup/email?nic=...
 *
 * Login itself is handled entirely by Supabase on the frontend.
 * The frontend:
 *   a) Calls Supabase signUp (email + password) → receives supabaseUid + JWT
 *   b) Calls /api/v1/auth/doctor/register with the form data + supabaseUid
 *   c) Backend stores the doctor record with status = PENDING
 *
 * For NIC-based login:
 *   a) Frontend calls GET /api/v1/public/lookup/email?nic={nic}
 *   b) Receives the doctor's email
 *   c) Uses that email + password to call Supabase signIn
 *   d) Receives JWT → uses it for all subsequent API calls
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthController {

    private final DoctorService doctorService;

    // ── Doctor self-registration ──────────────────────────────────────────────

    /**
     * POST /api/v1/auth/doctor/register
     *
     * Registers a new doctor profile in the system.
     * The doctor must have already created a Supabase Auth account and must
     * supply the resulting {@code supabaseUid} in the request body so the
     * local profile can be linked to the Supabase user.
     *
     * Registration flow:
     *   1. Doctor fills the registration form on the frontend.
     *   2. Frontend calls Supabase {@code signUp(email, password)}.
     *   3. Frontend calls this endpoint with all form fields + supabaseUid.
     *   4. Backend validates uniqueness (email, NIC, license number).
     *   5. Doctor record is saved with status = PENDING.
     *   6. Admin is notified in real-time via WebSocket (/topic/admin/doctor-pending).
     *   7. Doctor sees a "pending approval" message and cannot log in yet.
     *
     * Required fields:
     *   fullName, email, nic, specialization, contactNumber,
     *   yearsOfExperience, licenseNumber, supabaseUid
     */
    @PostMapping("/v1/auth/doctor/register")
    public ResponseEntity<ApiResponse<DoctorResponse>> registerDoctor(
            @Valid @RequestBody DoctorRegistrationRequest request) {

        log.info("Doctor registration request received for email: {}", request.getEmail());

        DoctorResponse registered = doctorService.register(request);

        log.info("Doctor registered successfully [id={}, status=PENDING]",
                registered.getDoctorId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok(
                        "Registration submitted successfully. " +
                        "Your account is pending admin approval. " +
                        "You will be notified once approved.",
                        registered));
    }

    // ── NIC → email lookup (used for NIC-based Supabase login) ───────────────

    /**
     * GET /api/v1/public/lookup/email?nic={nic}
     *
     * Returns the email address associated with the given NIC.
     * This is required because Supabase Auth identifies users by email,
     * but doctors prefer to log in using their NIC.
     *
     * Frontend login flow:
     *   1. Doctor enters NIC + password on the login screen.
     *   2. Frontend calls this endpoint to resolve the NIC → email.
     *   3. Frontend uses the returned email + the entered password to
     *      call Supabase {@code signInWithPassword(email, password)}.
     *   4. On success, Supabase returns a JWT which is used for all API calls.
     *
     * Returns 404 if no doctor with the given NIC is found.
     */
    @GetMapping("/v1/public/lookup/email")
    public ResponseEntity<ApiResponse<Map<String, String>>> getEmailByNic(
            @RequestParam String nic) {

        log.debug("Email lookup requested for NIC: {}", nic);

        String email = doctorService.getEmailByNic(nic);

        return ResponseEntity.ok(
                ApiResponse.ok(
                        "Email resolved successfully",
                        Map.of("email", email, "nic", nic)));
    }

    // ── Health / status check (public) ────────────────────────────────────────

    /**
     * GET /api/v1/public/status
     * Simple liveness check — returns the API status without requiring auth.
     * Used by the frontend to verify the backend is reachable before login.
     */
    @GetMapping("/v1/public/status")
    public ResponseEntity<ApiResponse<Map<String, String>>> status() {
        return ResponseEntity.ok(
                ApiResponse.ok(
                        "API is running",
                        Map.of(
                                "status",  "UP",
                                "service", "Hospital Management System API",
                                "version", "1.0.0")));
    }
}
