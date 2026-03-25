package com.ITP_IT_35.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SearchResponse {
    private String              query;
    private List<DoctorResponse>      doctors;
    private List<PatientResponse>     patients;
    private List<AppointmentResponse> appointments;
    private List<SessionResponse>     sessions;
    private List<PrescriptionResponse> prescriptions;
    private int totalResults;
}
