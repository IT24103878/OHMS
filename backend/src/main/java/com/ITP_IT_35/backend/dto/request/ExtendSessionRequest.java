package com.ITP_IT_35.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ExtendSessionRequest {

    @NotNull(message = "New end time is required")
    private LocalTime newEndTime;
}
