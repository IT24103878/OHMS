package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.request.AppointmentBookRequest;
import com.ITP_IT_35.backend.dto.response.AppointmentResponse;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;

import java.util.List;
import java.util.UUID;

public interface AppointmentService {
    AppointmentResponse book(AppointmentBookRequest request);
    AppointmentResponse getById(UUID appointmentId);
    List<AppointmentResponse> getAll();
    List<AppointmentResponse> getBySession(UUID sessionId);
    AppointmentResponse updateStatus(UUID appointmentId, AppointmentStatus newStatus);
    AppointmentResponse confirm(UUID appointmentId);
}
