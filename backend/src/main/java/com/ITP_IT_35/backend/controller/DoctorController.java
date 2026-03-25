package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.request.PrescriptionCreateRequest;
import com.ITP_IT_35.backend.dto.request.SessionCreateRequest;
import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.DoctorResponse;
import com.ITP_IT_35.backend.dto.response.PrescriptionResponse;
import com.ITP_IT_35.backend.dto.response.QueueResponse;
import com.ITP_IT_35.backend.dto.response.SessionResponse;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;
import com.ITP_IT_35.backend.exception.ForbiddenException;
import com.ITP_IT_35.backend.security.UserPrincipal;
import com.ITP_IT_35.backend.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * All routes under /api/v1/doctors/me — authenticated doctor only.
 *
 * The authenticated doctor's local DB UUID is read from the injected
 * UserPrincipal (set by JwtAuthenticationFilter → JwtUserResolver).
 */
@Slf4j
@RestController
@RequestMapping("/v1/doctors")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
public class DoctorController {

    private final DoctorService doctorService;

    // ── Profile ─────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/doctors/me
     * Returns the authenticated doctor's own profile.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<DoctorResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {

        requireApprovedDoctor(principal);
        DoctorResponse profile = doctorService.getProfile(principal.getLocalId());
        return ResponseEntity.ok(ApiResponse.ok("Profile fetched successfully", profile));
    }

    // ── Sessions ─────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/doctors/me/sessions?status=UPCOMING
     * Returns sessions for the authenticated doctor.
     * Optional query param: status (UPCOMING | ACTIVE | COMPLETED | CANCELLED)
     * Omit status to return ALL sessions.
     */
    @GetMapping("/me/sessions")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getMySessions(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) SessionStatus status) {

        requireApprovedDoctor(principal);
        List<SessionResponse> sessions =
                doctorService.getMySessions(principal.getLocalId(), status);
        return ResponseEntity.ok(ApiResponse.ok("Sessions fetched successfully", sessions));
    }

    /**
     * GET /api/v1/doctors/me/sessions/upcoming
     * Shorthand — returns only UPCOMING sessions from today onwards.
     */
    @GetMapping("/me/sessions/upcoming")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getUpcomingSessions(
            @AuthenticationPrincipal UserPrincipal principal) {

        requireApprovedDoctor(principal);
        List<SessionResponse> sessions =
                doctorService.getUpcomingSessions(principal.getLocalId());
        return ResponseEntity.ok(ApiResponse.ok("Upcoming sessions fetched", sessions));
    }

    /**
     * GET /api/v1/doctors/me/sessions/active
     * Returns only ACTIVE sessions (currently running).
     */
    @GetMapping("/me/sessions/active")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getActiveSessions(
            @AuthenticationPrincipal UserPrincipal principal) {

        requireApprovedDoctor(principal);
        List<SessionResponse> sessions =
                doctorService.getActiveSessions(principal.getLocalId());
        return ResponseEntity.ok(ApiResponse.ok("Active sessions fetched", sessions));
    }

    /**
     * GET /api/v1/doctors/me/sessions/{sessionId}
     * Returns a single session owned by the authenticated doctor.
     */
    @GetMapping("/me/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<SessionResponse>> getSessionById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID sessionId) {

        requireApprovedDoctor(principal);
        SessionResponse session =
                doctorService.getSessionById(principal.getLocalId(), sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Session fetched", session));
    }

    /**
     * POST /api/v1/doctors/me/sessions
     * Create a new session (doctor assigns a room and time slot).
     *
     * Body: { roomId, date, startTime, endTime, maxPatients }
     */
    @PostMapping("/me/sessions")
    public ResponseEntity<ApiResponse<SessionResponse>> createSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SessionCreateRequest request) {

        requireApprovedDoctor(principal);
        SessionResponse session =
                doctorService.createSession(principal.getLocalId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Session created successfully", session));
    }

    // ── Patient count ────────────────────────────────────────────────────────

    /**
     * GET /api/v1/doctors/me/patients/count
     * Returns total active appointment count across ALL of the doctor's sessions.
     * Used by the "Patients" menu item in the doctor dashboard.
     */
    @GetMapping("/me/patients/count")
    public ResponseEntity<ApiResponse<Long>> getPatientCount(
            @AuthenticationPrincipal UserPrincipal principal) {

        requireApprovedDoctor(principal);
        List<SessionResponse> all =
                doctorService.getMySessions(principal.getLocalId(), null);

        long total = all.stream()
                .mapToLong(SessionResponse::getBookedCount)
                .sum();

        return ResponseEntity.ok(ApiResponse.ok("Patient count fetched", total));
    }

    // ── Prescriptions──

    /**
     * GET /api/v1/doctors/me/prescriptions
     * Returns all prescriptions written by the authenticated doctor (latest first).
     */
    @GetMapping("/me/prescriptions")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getMyPrescriptions(
            @AuthenticationPrincipal UserPrincipal principal) {

        requireApprovedDoctor(principal);
        List<PrescriptionResponse> prescriptions =
                doctorService.getMyPrescriptions(principal.getLocalId());
        return ResponseEntity.ok(
                ApiResponse.ok("Prescriptions fetched successfully", prescriptions));
    }

    /**
     * GET /api/v1/doctors/me/prescriptions/{prescriptionId}
     * Returns a single prescription owned by the authenticated doctor.
     */
    @GetMapping("/me/prescriptions/{prescriptionId}")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> getPrescriptionById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID prescriptionId) {

        requireApprovedDoctor(principal);
        PrescriptionResponse prescription =
                doctorService.getPrescriptionById(principal.getLocalId(), prescriptionId);
        return ResponseEntity.ok(ApiResponse.ok("Prescription fetched", prescription));
    }

    /**
     * POST /api/v1/doctors/me/prescriptions
     * Create a prescription with one or more medicine line items.
     *
     * Body: { patientId, sessionId, appointmentId?, diagnosis?, notes?, medicines: [...] }
     */
    @PostMapping("/me/prescriptions")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> createPrescription(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PrescriptionCreateRequest request) {

        requireApprovedDoctor(principal);
        PrescriptionResponse prescription =
                doctorService.createPrescription(principal.getLocalId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Prescription created successfully", prescription));
    }

    // ── Live Queue ────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/doctors/me/queue/{sessionId}
     * Returns the current live queue state for one of the doctor's sessions.
     */
    @GetMapping("/me/queue/{sessionId}")
    public ResponseEntity<ApiResponse<QueueResponse>> getQueue(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID sessionId) {

        requireApprovedDoctor(principal);
        QueueResponse queue =
                doctorService.getQueue(principal.getLocalId(), sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Queue state fetched", queue));
    }

    /**
     * POST /api/v1/doctors/me/queue/{sessionId}/advance
     * Advance the queue by 1 (call the next patient).
     * Broadcasts the update via WebSocket to /topic/queue/{sessionId}.
     */
    @PostMapping("/me/queue/{sessionId}/advance")
    public ResponseEntity<ApiResponse<QueueResponse>> advanceQueue(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID sessionId) {

        requireApprovedDoctor(principal);
        QueueResponse queue =
                doctorService.advanceQueue(principal.getLocalId(), sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Queue advanced", queue));
    }

    // ── Private helper ────────────────────────────────────────────────────────

    /**
     * Ensures the authenticated principal is an APPROVED doctor.
     * PENDING / REJECTED doctors are blocked even though they hold a valid JWT.
     */
    private void requireApprovedDoctor(UserPrincipal principal) {
        if ("ROLE_DOCTOR_PENDING".equals(principal.getRole())) {
            throw new ForbiddenException(
                    "Your registration is pending admin approval. " +
                    "You will be notified once approved.");
        }
    }
}
