package com.ITP_IT_35.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionCreateRequest {

    @NotNull(message = "Patient ID is required")
    private UUID patientId;

    @NotNull(message = "Session ID is required")
    private UUID sessionId;

    private UUID appointmentId;

    @Size(max = 1000, message = "Diagnosis must not exceed 1000 characters")
    private String diagnosis;

    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;

    @NotEmpty(message = "At least one medicine is required")
    @Valid
    private List<PrescriptionItemRequest> medicines;


    // ── Nested DTO ──────────────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionItemRequest {

        @NotBlank(message = "Medicine name is required")
        @Size(max = 200, message = "Medicine name must not exceed 200 characters")
        private String medicineName;

        @NotBlank(message = "Dosage is required")
        @Size(max = 100, message = "Dosage must not exceed 100 characters")
        private String dosage;

        @NotBlank(message = "Frequency is required")
        @Size(max = 100, message = "Frequency must not exceed 100 characters")
        private String frequency;

        @Size(max = 100, message = "Duration must not exceed 100 characters")
        private String duration;

        @Min(value = 1, message = "Quantity must be at least 1")
        private Short quantity;

        @Size(max = 500, message = "Instructions must not exceed 500 characters")
        private String instructions;
    }
}
