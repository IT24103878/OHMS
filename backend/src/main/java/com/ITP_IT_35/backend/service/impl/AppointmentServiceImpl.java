package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.request.AppointmentBookRequest;
import com.ITP_IT_35.backend.dto.response.AppointmentResponse;
import com.ITP_IT_35.backend.entity.*;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;
import com.ITP_IT_35.backend.exception.BadRequestException;
import com.ITP_IT_35.backend.exception.ResourceNotFoundException;
import com.ITP_IT_35.backend.repository.*;
import com.ITP_IT_35.backend.service.AppointmentService;
import com.ITP_IT_35.backend.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository     patientRepository;
    private final SessionRepository     sessionRepository;
    private final EmailService          emailService;

    @Override
    @Transactional
    public AppointmentResponse book(AppointmentBookRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));
        Session session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", request.getSessionId()));

        if (session.getStatus() == SessionStatus.COMPLETED || session.getStatus() == SessionStatus.CANCELLED) {
            throw new BadRequestException("Cannot book an appointment in a " + session.getStatus() + " session.");
        }
        if (appointmentRepository.existsBySessionSessionIdAndPatientPatientId(
                request.getSessionId(), request.getPatientId())) {
            throw new BadRequestException("Patient already has an appointment in this session.");
        }
        long active = appointmentRepository.countActiveBySession(request.getSessionId());
        if (active >= session.getMaxPatients()) {
            throw new BadRequestException("Session is fully booked (max " + session.getMaxPatients() + " patients).");
        }

        int nextQueue = appointmentRepository.getNextQueueNumber(request.getSessionId());

        Appointment appt = Appointment.builder()
                .patient(patient).session(session)
                .queueNumber((short) nextQueue)
                .status(AppointmentStatus.BOOKED)
                .bookedVia(request.getBookedVia())
                .notes(request.getNotes())
                .build();

        Appointment saved = appointmentRepository.save(appt);
        log.info("Appointment booked [id={}, patient={}, session={}, queue={}]",
                saved.getAppointmentId(), patient.getEmail(), session.getSessionId(), nextQueue);

        // Send booking confirmation email (async)
        emailService.sendBookingConfirmation(saved);

        return mapToResponse(saved);
    }

    @Override
    public AppointmentResponse getById(UUID appointmentId) {
        return mapToResponse(findById(appointmentId));
    }

    @Override
    public List<AppointmentResponse> getAll() {
        return appointmentRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponse> getBySession(UUID sessionId) {
        return appointmentRepository.findBySessionOrderedByQueue(sessionId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AppointmentResponse updateStatus(UUID appointmentId, AppointmentStatus newStatus) {
        Appointment appt = findById(appointmentId);
        appt.setStatus(newStatus);
        return mapToResponse(appointmentRepository.save(appt));
    }

    @Override
    @Transactional
    public AppointmentResponse confirm(UUID appointmentId) {
        Appointment appt = findById(appointmentId);
        if (appt.getStatus() == AppointmentStatus.CONFIRMED) {
            throw new BadRequestException("Already confirmed.");
        }
        if (appt.getStatus() != AppointmentStatus.BOOKED) {
            throw new BadRequestException("Only BOOKED appointments can be confirmed.");
        }
        appt.setStatus(AppointmentStatus.CONFIRMED);
        appt.setConfirmedAt(OffsetDateTime.now());
        return mapToResponse(appointmentRepository.save(appt));
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private Appointment findById(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
    }

    AppointmentResponse mapToResponse(Appointment a) {
        Session s = a.getSession(); Doctor d = s.getDoctor(); Room r = s.getRoom();
        Payment py = a.getPayment();
        return AppointmentResponse.builder()
                .appointmentId(a.getAppointmentId()).queueNumber(a.getQueueNumber())
                .status(a.getStatus()).bookedVia(a.getBookedVia()).notes(a.getNotes())
                .confirmedAt(a.getConfirmedAt()).createdAt(a.getCreatedAt())
                .patientId(a.getPatient().getPatientId()).patientName(a.getPatient().getFullName())
                .patientEmail(a.getPatient().getEmail()).patientContact(a.getPatient().getContactNumber())
                .sessionId(s.getSessionId()).sessionDate(s.getDate())
                .sessionStartTime(s.getStartTime()).sessionEndTime(s.getEndTime())
                .sessionStatus(s.getStatus().name())
                .doctorId(d.getDoctorId()).doctorName(d.getFullName()).specialization(d.getSpecialization())
                .roomNumber(r.getRoomNumber()).roomType(r.getType().name())
                .paymentId(py != null ? py.getPaymentId() : null)
                .paymentStatus(py != null ? py.getStatus().name() : null)
                .paymentMethod(py != null && py.getPaymentMethod() != null ? py.getPaymentMethod().name() : null)
                .amount(py != null ? py.getAmount() : null)
                .build();
    }
}
