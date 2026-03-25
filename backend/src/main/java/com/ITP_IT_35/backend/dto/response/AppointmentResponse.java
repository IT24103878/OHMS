package com.ITP_IT_35.backend.dto.response;

import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AppointmentResponse {

    private UUID appointmentId;
    private int  queueNumber;
    private AppointmentStatus status;
    private String bookedVia;
    private String notes;
    private OffsetDateTime confirmedAt;
    private OffsetDateTime createdAt;

    // Patient
    private UUID   patientId;
    private String patientName;
    private String patientEmail;
    private String patientContact;

    // Session / Doctor / Room
    private UUID      sessionId;
    private LocalDate sessionDate;
    private LocalTime sessionStartTime;
    private LocalTime sessionEndTime;
    private String    sessionStatus;
    private UUID      doctorId;
    private String    doctorName;
    private String    specialization;
    private String    roomNumber;
    private String    roomType;

    // Payment (nullable)
    private UUID   paymentId;
    private String paymentStatus;
    private String paymentMethod;
    private java.math.BigDecimal amount;
}
