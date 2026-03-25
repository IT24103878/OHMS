package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.request.PatientRegistrationRequest;
import com.ITP_IT_35.backend.dto.response.AppointmentResponse;
import com.ITP_IT_35.backend.dto.response.PatientResponse;

import java.util.List;
import java.util.UUID;

public interface PatientService {
    PatientResponse register(PatientRegistrationRequest request);
    PatientResponse getById(UUID patientId);
    PatientResponse getBySupabaseUid(UUID supabaseUid);
    List<PatientResponse> getAll();
    PatientResponse update(UUID patientId, PatientRegistrationRequest request);
    List<AppointmentResponse> getAppointments(UUID patientId);
    /** Confirm an appointment from the reminder email link. Returns updated appointment. */
    AppointmentResponse confirmAppointment(UUID appointmentId);
}
