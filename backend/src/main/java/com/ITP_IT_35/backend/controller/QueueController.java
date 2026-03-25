package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.DualQueueResponse;
import com.ITP_IT_35.backend.service.QueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Live Queue endpoints.
 *
 * GET  /api/v1/queue/{sessionId}                    — get queue state (any authenticated user)
 * POST /api/v1/queue/{sessionId}/advance             — advance main queue (ADMIN / DOCTOR)
 * POST /api/v1/queue/{sessionId}/advance-waiting     — advance waiting queue (ADMIN / DOCTOR)
 *
 * WebSocket topic: /topic/queue/{sessionId}
 * Broadcasts DualQueueResponse on every advance.
 */
@Slf4j
@RestController
@RequestMapping("/v1/queue")
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    /**
     * GET /api/v1/queue/{sessionId}
     * Returns the current live queue state for a session.
     * Accessible by any authenticated user (patients, doctors, admins, staff).
     */
    @GetMapping("/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DualQueueResponse>> getQueue(
            @PathVariable UUID sessionId) {
        DualQueueResponse queue = queueService.getQueue(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Queue state fetched", queue));
    }

    /**
     * POST /api/v1/queue/{sessionId}/advance
     * Advance the main (confirmed) queue by 1.
     * Broadcasts WebSocket update to /topic/queue/{sessionId}.
     */
    @PostMapping("/{sessionId}/advance")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'STAFF')")
    public ResponseEntity<ApiResponse<DualQueueResponse>> advanceMain(
            @PathVariable UUID sessionId) {
        log.info("Advancing main queue for session {}", sessionId);
        DualQueueResponse queue = queueService.advanceMainQueue(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Queue advanced", queue));
    }

    /**
     * POST /api/v1/queue/{sessionId}/advance-waiting
     * Advance the waiting (unconfirmed) queue by 1.
     * Broadcasts WebSocket update to /topic/queue/{sessionId}.
     */
    @PostMapping("/{sessionId}/advance-waiting")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'STAFF')")
    public ResponseEntity<ApiResponse<DualQueueResponse>> advanceWaiting(
            @PathVariable UUID sessionId) {
        log.info("Advancing waiting queue for session {}", sessionId);
        DualQueueResponse queue = queueService.advanceWaitingQueue(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Waiting queue advanced", queue));
    }
}
