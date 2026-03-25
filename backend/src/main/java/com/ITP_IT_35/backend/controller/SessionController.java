package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.request.ExtendSessionRequest;
import com.ITP_IT_35.backend.dto.request.SessionCreateRequest;
import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.SessionResponse;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;
import com.ITP_IT_35.backend.service.SessionService;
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
 * Session management endpoints.
 *
 * GET  /api/v1/sessions                     — all sessions (ADMIN)
 * GET  /api/v1/sessions/active              — upcoming & active (ADMIN / DOCTOR / PATIENT)
 * GET  /api/v1/sessions/{sessionId}         — single session (ADMIN / DOCTOR)
 * POST /api/v1/sessions                     — create (ADMIN, doctor specified in body)
 * PUT  /api/v1/sessions/{sessionId}/status  — update status (ADMIN)
 * PUT  /api/v1/sessions/{sessionId}/extend  — extend end time (ADMIN / DOCTOR)
 */
@Slf4j
@RestController
@RequestMapping("/v1/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    /**
     * GET /api/v1/sessions
     * Returns all sessions. Admin-only.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Sessions fetched", sessionService.getAll()));
    }

    /**
     * GET /api/v1/sessions/active
     * Returns sessions with status UPCOMING or ACTIVE.
     * Available to admins, doctors, and patients (for booking).
     */
    @GetMapping("/active")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getActive() {
        return ResponseEntity.ok(ApiResponse.ok("Active sessions fetched",
                sessionService.getActiveSessions()));
    }

    /**
     * GET /api/v1/sessions/status/{status}
     * Returns sessions filtered by status.
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getByStatus(
            @PathVariable SessionStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Sessions fetched by status",
                sessionService.getByStatus(status)));
    }

    /**
     * GET /api/v1/sessions/{sessionId}
     * Returns a single session by ID.
     */
    @GetMapping("/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SessionResponse>> getById(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(ApiResponse.ok("Session fetched", sessionService.getById(sessionId)));
    }

    /**
     * POST /api/v1/sessions
     * Create a session for a specific doctor (admin flow).
     * Body: { doctorId, roomId, date, startTime, endTime, maxPatients }
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SessionResponse>> createForAdmin(
            @Valid @RequestBody SessionCreateRequest request) {

        if (request.getDoctorId() == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("doctorId is required for admin session creation"));
        }
        log.info("Admin creating session [doctorId={}, roomId={}]",
                request.getDoctorId(), request.getRoomId());
        SessionResponse session = sessionService.createForAdmin(request.getDoctorId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Session created successfully", session));
    }

    /**
     * PUT /api/v1/sessions/{sessionId}/status
     * Update a session's status (UPCOMING → ACTIVE → COMPLETED / CANCELLED).
     * Body: { "status": "ACTIVE" }
     */
    @PutMapping("/{sessionId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ApiResponse<SessionResponse>> updateStatus(
            @PathVariable UUID sessionId,
            @RequestBody Map<String, String> body) {

        SessionStatus newStatus;
        try {
            newStatus = SessionStatus.valueOf(body.get("status").toUpperCase());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid session status: " + body.get("status")));
        }

        log.info("Updating session {} status to {}", sessionId, newStatus);
        SessionResponse session = sessionService.updateStatus(sessionId, newStatus);
        return ResponseEntity.ok(ApiResponse.ok("Session status updated", session));
    }

    /**
     * PUT /api/v1/sessions/{sessionId}/extend
     * Extend the session's end time.
     * Body: { "newEndTime": "14:30" }
     */
    @PutMapping("/{sessionId}/extend")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ApiResponse<SessionResponse>> extendSession(
            @PathVariable UUID sessionId,
            @Valid @RequestBody ExtendSessionRequest request) {

        log.info("Extending session {} to {}", sessionId, request.getNewEndTime());
        SessionResponse session = sessionService.extendSession(sessionId, request.getNewEndTime());
        return ResponseEntity.ok(ApiResponse.ok("Session extended successfully", session));
    }
}
