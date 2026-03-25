package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.request.StaffRegistrationRequest;
import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.StaffResponse;
import com.ITP_IT_35.backend.service.StaffService;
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
 * Staff management endpoints.
 *
 * Public:
 *   GET /api/v1/public/lookup/staff-email?eid=... — used by admin login flow
 *
 * Admin-only:
 *   POST   /api/v1/staff             — register new staff
 *   GET    /api/v1/staff             — list all staff
 *   GET    /api/v1/staff/{staffId}   — get by ID
 *   PUT    /api/v1/staff/{staffId}   — update
 *   DELETE /api/v1/staff/{staffId}   — deactivate
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    // ── Public: EID → email lookup (for Supabase-based admin login) ──────────

    /**
     * GET /api/v1/public/lookup/staff-email?eid=EMP-001
     * Returns the email associated with the given EID.
     * The frontend uses this to resolve EID → email before calling Supabase signIn.
     */
    @GetMapping("/v1/public/lookup/staff-email")
    public ResponseEntity<ApiResponse<Map<String, String>>> getEmailByEid(
            @RequestParam String eid) {

        log.debug("Staff email lookup for EID: {}", eid);
        String email = staffService.getEmailByEid(eid);
        return ResponseEntity.ok(ApiResponse.ok("Email resolved",
                Map.of("email", email, "eid", eid)));
    }

    // ── Admin-only endpoints ──────────────────────────────────────────────────

    /**
     * POST /api/v1/staff
     * Register a new staff member. Auto-generates EID.
     */
    @PostMapping("/v1/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StaffResponse>> register(
            @Valid @RequestBody StaffRegistrationRequest request) {

        log.info("Staff registration: email={}", request.getEmail());
        StaffResponse staff = staffService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Staff registered successfully", staff));
    }

    /**
     * GET /api/v1/staff
     * List all staff members.
     */
    @GetMapping("/v1/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<StaffResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Staff fetched", staffService.getAll()));
    }

    /**
     * GET /api/v1/staff/{staffId}
     * Get a single staff member by ID.
     */
    @GetMapping("/v1/staff/{staffId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StaffResponse>> getById(@PathVariable UUID staffId) {
        return ResponseEntity.ok(ApiResponse.ok("Staff fetched", staffService.getById(staffId)));
    }

    /**
     * PUT /api/v1/staff/{staffId}
     * Update staff member details.
     */
    @PutMapping("/v1/staff/{staffId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StaffResponse>> update(
            @PathVariable UUID staffId,
            @RequestBody StaffRegistrationRequest request) {

        StaffResponse updated = staffService.update(staffId, request);
        return ResponseEntity.ok(ApiResponse.ok("Staff updated", updated));
    }

    /**
     * DELETE /api/v1/staff/{staffId}
     * Soft-delete (deactivate) a staff member.
     */
    @DeleteMapping("/v1/staff/{staffId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID staffId) {
        staffService.deactivate(staffId);
        return ResponseEntity.ok(ApiResponse.ok("Staff deactivated", null));
    }
}
