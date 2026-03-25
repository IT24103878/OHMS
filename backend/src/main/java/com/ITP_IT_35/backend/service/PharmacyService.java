package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.response.PharmacyResponse;

import java.util.List;
import java.util.UUID;

public interface PharmacyService {
    List<PharmacyResponse> getAll();
    List<PharmacyResponse> getAvailable();
    PharmacyResponse getById(UUID pharmacyId);
    PharmacyResponse updateAvailability(UUID pharmacyId, boolean available);
}
