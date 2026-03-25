package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.request.StaffRegistrationRequest;
import com.ITP_IT_35.backend.dto.response.StaffResponse;

import java.util.List;
import java.util.UUID;

public interface StaffService {
    StaffResponse register(StaffRegistrationRequest request);
    StaffResponse getById(UUID staffId);
    List<StaffResponse> getAll();
    /** Lookup staff email by EID — used for frontend EID-based Supabase login. */
    String getEmailByEid(String eid);
    StaffResponse update(UUID staffId, StaffRegistrationRequest request);
    void deactivate(UUID staffId);
}
