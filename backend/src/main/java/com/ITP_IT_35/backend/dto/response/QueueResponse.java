package com.ITP_IT_35.backend.dto.response;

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
public class QueueResponse {

    // ── Queue state ─────────────────────────────────────────────────
    private UUID queueId;
    private int currentNumber;
    private OffsetDateTime lastCalledAt;
    private OffsetDateTime lastUpdated;

    // ── Session context ─────────────────────────────────────────────
    private UUID sessionId;
    private LocalDate sessionDate;
    private LocalTime sessionStartTime;
    private LocalTime sessionEndTime;
    private String sessionStatus;
    private short maxPatients;

    // ── Doctor context ──────────────────────────────────────────────
    private UUID doctorId;
    private String doctorName;
    private String specialization;

    // ── Room context ────────────────────────────────────────────────
    private String roomNumber;
    private String roomType;
    private Integer floor;

    // ── Derived stats (computed at query time) ───────────────────────
    private long totalBooked;       // all non-cancelled appointments
    private long remaining;         // patients still to be seen
}
