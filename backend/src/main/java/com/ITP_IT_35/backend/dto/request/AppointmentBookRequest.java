package com.ITP_IT_35.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AppointmentBookRequest {

    @NotNull(message = "Patient ID is required")
    private UUID patientId;

    @NotNull(message = "Session ID is required")
    private UUID sessionId;

    /** MANUAL (default) | CHATBOT | SELF_SERVICE */
    private String bookedVia = "MANUAL";

    private String notes;
}
