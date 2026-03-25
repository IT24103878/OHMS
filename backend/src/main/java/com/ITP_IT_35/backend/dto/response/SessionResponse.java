package com.ITP_IT_35.backend.dto.response;

import com.ITP_IT_35.backend.entity.enums.SessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponse {

    private UUID sessionId;

    // ── Doctor info (light) ─────────────────────────────────────────
    private UUID doctorId;
    private String doctorName;
    private String specialization;

    // ── Room info ───────────────────────────────────────────────────
    private UUID roomId;
    private String roomNumber;
    private String roomType;
    private Integer floor;

    // ── Schedule ────────────────────────────────────────────────────
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    // ── Status & capacity ───────────────────────────────────────────
    private SessionStatus status;
    private short maxPatients;
    private long bookedCount;       // active appointments (not cancelled / no-show)
    private long completedCount;
    private long cancelledCount;
    private long noShowCount;
    private long slotsRemaining;

    // ── Live queue snapshot (populated only when ACTIVE) ────────────
    private Integer currentQueueNumber;
    private OffsetDateTime lastCalledAt;

    // ── Audit ───────────────────────────────────────────────────────
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
