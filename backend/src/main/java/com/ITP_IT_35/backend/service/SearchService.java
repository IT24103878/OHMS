package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.response.SearchResponse;

public interface SearchService {
    /**
     * Searches across doctors, patients, appointments, sessions, prescriptions.
     * @param query search term
     * @param type  optional filter: DOCTOR | PATIENT | APPOINTMENT | SESSION | PRESCRIPTION | ALL
     */
    SearchResponse search(String query, String type);
}
