package com.ITP_IT_35.backend.controller;

import com.ITP_IT_35.backend.dto.response.ApiResponse;
import com.ITP_IT_35.backend.dto.response.SearchResponse;
import com.ITP_IT_35.backend.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Global search endpoint.
 *
 * GET /api/v1/search?q=&type=
 *   type: ALL | DOCTOR | PATIENT | APPOINTMENT | SESSION | PRESCRIPTION
 */
@Slf4j
@RestController
@RequestMapping("/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    /**
     * GET /api/v1/search?q=Smith&type=DOCTOR
     * Performs a free-text search across entities.
     * Available to admin and staff users.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<SearchResponse>> search(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "ALL") String type) {

        log.debug("Search request: q={}, type={}", q, type);
        SearchResponse result = searchService.search(q, type);
        return ResponseEntity.ok(ApiResponse.ok("Search completed", result));
    }
}
