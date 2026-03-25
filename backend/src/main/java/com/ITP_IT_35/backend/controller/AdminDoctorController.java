package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.DoctorResponse;
import com.ITP_IT_35.backend.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Admin-only endpoints for doctor management.
 * All routes under /api/v1/admin/doctors
 * Requires ROLE_ADMIN (staff with role = ADMIN).
 */
@Slf4j
@RestController
@RequestMapping("/v1/admin/doctors")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDoctorController {

    private final DoctorService doctorService;

    // ── Overview ─────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/admin/doctors
     * Returns every doctor in the system regardless of status.
     * Used by the admin panel "All Doctors" table.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DoctorResponse>>> getAllDoctors() {
        List<DoctorResponse> doctors = doctorService.getAllDoctors();
        return ResponseEntity.ok(
                ApiResponse.ok("All doctors fetched successfully", doctors));
    }

    /**
     * GET /api/v1/admin/doctors/pending
     * Returns doctors whose status is PENDING — the approval queue.
     * The admin dashboard polls / subscribes to this on load and
     * also receives real-time pushes via WebSocket topic
     * /topic/admin/doctor-pending whenever a new doctor registers.
     */
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<DoctorResponse>>> getPendingDoctors() {
        List<DoctorResponse> pending = doctorService.getPendingDoctors();
        return ResponseEntity.ok(
                ApiResponse.ok("Pending doctors fetched successfully", pending));
    }

    /**
     * GET /api/v1/admin/doctors/{doctorId}
     * Returns a single doctor's full profile (any status).
     */
    @GetMapping("/{doctorId}")
    public ResponseEntity<ApiResponse<DoctorResponse>> getDoctorById(
            @PathVariable UUID doctorId) {

        DoctorResponse doctor = doctorService.getProfile(doctorId);
        return ResponseEntity.ok(ApiResponse.ok("Doctor fetched successfully", doctor));
    }

    // ── Approval workflow ─────────────────────────────────────────────────────

    /**
     * PUT /api/v1/admin/doctors/{doctorId}/approve
     *
     * Changes the doctor's status from PENDING → APPROVED.
     * After approval the doctor can:
     *   - Log in and access the doctor dashboard
     *   - Create sessions and assign rooms
     *   - Write prescriptions
     *
     * A WebSocket notification is also pushed to:
     *   /topic/doctor/{doctorId}/status
     * so the doctor's browser can detect the approval in real-time.
     */
    @PutMapping("/{doctorId}/approve")
    public ResponseEntity<ApiResponse<DoctorResponse>> approveDoctor(
            @PathVariable UUID doctorId) {

        log.info("Admin approving doctor [id={}]", doctorId);
        DoctorResponse approved = doctorService.approveDoctor(doctorId);
        return ResponseEntity.ok(
                ApiResponse.ok("Doctor approved successfully", approved));
    }

    /**
     * PUT /api/v1/admin/doctors/{doctorId}/reject
     *
     * Changes the doctor's status from PENDING → REJECTED.
     * An optional reason can be supplied in the request body:
     *   { "reason": "License could not be verified" }
     *
     * A WebSocket notification is pushed to:
     *   /topic/doctor/{doctorId}/status
     */
    @PutMapping("/{doctorId}/reject")
    public ResponseEntity<ApiResponse<DoctorResponse>> rejectDoctor(
            @PathVariable UUID doctorId,
            @RequestBody(required = false) Map<String, String> body) {

        String reason = (body != null) ? body.getOrDefault("reason", "No reason provided")
                                       : "No reason provided";

        log.info("Admin rejecting doctor [id={}, reason={}]", doctorId, reason);
        DoctorResponse rejected = doctorService.rejectDoctor(doctorId, reason);
        return ResponseEntity.ok(
                ApiResponse.ok("Doctor rejected successfully", rejected));
    }
}
