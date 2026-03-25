package com.ITP_IT_35.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** Full dual-queue state — broadcast via WebSocket and returned by REST. */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DualQueueResponse {

    // ── Queue state ────────────────────────────────────────────────
    private UUID   queueId;
    private int    currentNumber;           // current in main queue
    private int    waitingCurrentNumber;    // current in waiting queue
    private boolean isInWaitingQueue;
    private OffsetDateTime lastCalledAt;
    private OffsetDateTime lastUpdated;

    // ── Session context ────────────────────────────────────────────
    private UUID      sessionId;
    private LocalDate sessionDate;
    private LocalTime sessionStartTime;
    private LocalTime sessionEndTime;
    private String    sessionStatus;
    private short     maxPatients;

    // ── Doctor context ─────────────────────────────────────────────
    private UUID   doctorId;
    private String doctorName;
    private String specialization;

    // ── Room context ───────────────────────────────────────────────
    private String  roomNumber;
    private String  roomType;
    private Integer floor;

    // ── Counts ────────────────────────────────────────────────────
    private long confirmedWaiting;    // confirmed, not yet served
    private long unconfirmedWaiting;  // booked but not confirmed

    // ── Upcoming numbers (for patient screen — "patients ahead of you") ──
    private List<Integer> upcomingMainQueueNumbers;
    private List<Integer> upcomingWaitingQueueNumbers;
}
