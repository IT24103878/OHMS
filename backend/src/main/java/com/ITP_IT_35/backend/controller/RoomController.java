package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.RoomResponse;
import com.ITP_IT_35.backend.entity.enums.RoomStatus;
import com.ITP_IT_35.backend.entity.enums.RoomType;
import com.ITP_IT_35.backend.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Room management endpoints.
 *
 * GET  /api/v1/rooms              — list all rooms (ADMIN / DOCTOR)
 * GET  /api/v1/rooms/available    — list available rooms (ADMIN / DOCTOR)
 * GET  /api/v1/rooms/{roomId}     — get by ID (ADMIN / DOCTOR)
 * PUT  /api/v1/rooms/{roomId}/status — update status (ADMIN)
 */
@Slf4j
@RestController
@RequestMapping("/v1/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    /**
     * GET /api/v1/rooms
     * Returns all rooms. Accessible by both admins and doctors (for session creation).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Rooms fetched", roomService.getAll()));
    }

    /**
     * GET /api/v1/rooms/available
     * Returns only AVAILABLE rooms. Used when creating a new session.
     */
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAvailable() {
        return ResponseEntity.ok(ApiResponse.ok("Available rooms fetched", roomService.getAvailable()));
    }

    /**
     * GET /api/v1/rooms/type/{type}
     * Returns rooms filtered by type (CONSULTATION / PROCEDURE / EMERGENCY / etc.)
     */
    @GetMapping("/type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getByType(@PathVariable RoomType type) {
        return ResponseEntity.ok(ApiResponse.ok("Rooms fetched by type", roomService.getByType(type)));
    }

    /**
     * GET /api/v1/rooms/{roomId}
     * Returns a single room by ID.
     */
    @GetMapping("/{roomId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ApiResponse<RoomResponse>> getById(@PathVariable UUID roomId) {
        return ResponseEntity.ok(ApiResponse.ok("Room fetched", roomService.getById(roomId)));
    }

    /**
     * PUT /api/v1/rooms/{roomId}/status
     * Admin only: update the room status.
     * Body: { "status": "AVAILABLE" | "OCCUPIED" }
     */
    @PutMapping("/{roomId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RoomResponse>> updateStatus(
            @PathVariable UUID roomId,
            @RequestBody Map<String, String> body) {

        RoomStatus newStatus;
        try {
            newStatus = RoomStatus.valueOf(body.get("status").toUpperCase());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid room status: " + body.get("status")));
        }

        log.info("Updating room {} status to {}", roomId, newStatus);
        RoomResponse updated = roomService.updateStatus(roomId, newStatus);
        return ResponseEntity.ok(ApiResponse.ok("Room status updated", updated));
    }
}
