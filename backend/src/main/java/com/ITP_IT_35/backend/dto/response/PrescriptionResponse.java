package com.ITP_IT_35.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionResponse {

    private UUID prescriptionId;

    // ── Patient info ────────────────────────────────────────────────
    private UUID patientId;
    private String patientName;
    private String patientEmail;
    private String patientContact;

    // ── Doctor info ─────────────────────────────────────────────────
    private UUID doctorId;
    private String doctorName;
    private String specialization;

    // ── Session info ────────────────────────────────────────────────
    private UUID sessionId;
    private LocalDate sessionDate;

    // ── Appointment reference ───────────────────────────────────────
    private UUID appointmentId;

    // ── Prescription content ────────────────────────────────────────
    private String diagnosis;
    private String notes;
    private boolean isDispensed;

    // ── Medicine line items ─────────────────────────────────────────
    private List<PrescriptionItemResponse> medicines;

    // ── Audit ───────────────────────────────────────────────────────
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;


    // ── Nested DTO ──────────────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionItemResponse {

        private UUID itemId;
        private String medicineName;
        private String dosage;
        private String frequency;
        private String duration;
        private Short quantity;
        private String instructions;
    }
}
