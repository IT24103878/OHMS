package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.request.SessionCreateRequest;
import com.ITP_IT_35.backend.dto.response.SessionResponse;
import com.ITP_IT_35.backend.entity.*;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import com.ITP_IT_35.backend.entity.enums.DoctorStatus;
import com.ITP_IT_35.backend.entity.enums.RoomStatus;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;
import com.ITP_IT_35.backend.exception.BadRequestException;
import com.ITP_IT_35.backend.exception.ForbiddenException;
import com.ITP_IT_35.backend.exception.ResourceNotFoundException;
import com.ITP_IT_35.backend.repository.*;
import com.ITP_IT_35.backend.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SessionServiceImpl implements SessionService {

    private final SessionRepository     sessionRepository;
    private final DoctorRepository      doctorRepository;
    private final RoomRepository        roomRepository;
    private final AppointmentRepository appointmentRepository;
    private final QueueRepository       queueRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public SessionResponse createForAdmin(UUID doctorId, SessionCreateRequest request) {
        request.validate();
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", doctorId));
        if (doctor.getStatus() != DoctorStatus.APPROVED) {
            throw new ForbiddenException("Only approved doctors can have sessions.");
        }
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", request.getRoomId()));
        List<Session> conflicts = sessionRepository.findConflictingSessions(
                request.getRoomId(), request.getDate(), request.getStartTime(), request.getEndTime());
        if (!conflicts.isEmpty()) {
            throw new BadRequestException("Room " + room.getRoomNumber() + " has a scheduling conflict.");
        }
        Session session = Session.builder()
                .doctor(doctor).room(room).date(request.getDate())
                .startTime(request.getStartTime()).endTime(request.getEndTime())
                .originalEndTime(request.getEndTime())
                .maxPatients(request.getMaxPatients()).status(SessionStatus.UPCOMING).build();
        Session saved = sessionRepository.save(session);
        queueRepository.save(Queue.builder().session(saved).currentNumber((short) 0)
                .lastUpdated(OffsetDateTime.now()).build());
        // Mark room as OCCUPIED
        room.setStatus(RoomStatus.OCCUPIED);
        roomRepository.save(room);
        log.info("Session created by admin [id={}, doctor={}, room={}]",
                saved.getSessionId(), doctorId, room.getRoomNumber());
        return buildResponse(saved);
    }

    @Override
    public SessionResponse getById(UUID sessionId) {
        return buildResponse(findById(sessionId));
    }

    @Override
    public List<SessionResponse> getAll() {
        return sessionRepository.findAll().stream().map(this::buildResponse).collect(Collectors.toList());
    }

    @Override
    public List<SessionResponse> getByStatus(SessionStatus status) {
        return sessionRepository.findByStatus(status).stream().map(this::buildResponse).collect(Collectors.toList());
    }

    @Override
    public List<SessionResponse> getActiveSessions() {
        return sessionRepository.findByStatusIn(
                List.of(SessionStatus.UPCOMING, SessionStatus.ACTIVE))
                .stream().map(this::buildResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SessionResponse updateStatus(UUID sessionId, SessionStatus newStatus) {
        Session session = findById(sessionId);
        SessionStatus old = session.getStatus();
        session.setStatus(newStatus);
        if (newStatus == SessionStatus.COMPLETED || newStatus == SessionStatus.CANCELLED) {
            session.getRoom().setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(session.getRoom());
        }
        Session saved = sessionRepository.save(session);
        log.info("Session status changed [id={} {} → {}]", sessionId, old, newStatus);
        messagingTemplate.convertAndSend("/topic/sessions/" + sessionId + "/status",
                newStatus.name());
        return buildResponse(saved);
    }

    @Override
    @Transactional
    public SessionResponse extendSession(UUID sessionId, LocalTime newEndTime) {
        Session session = findById(sessionId);
        if (!newEndTime.isAfter(session.getEndTime())) {
            throw new BadRequestException("New end time must be later than current end time (" + session.getEndTime() + ").");
        }
        if (session.getOriginalEndTime() == null) {
            session.setOriginalEndTime(session.getEndTime());
        }
        session.setEndTime(newEndTime);
        session.setExtendedCount((short) (session.getExtendedCount() + 1));
        Session saved = sessionRepository.save(session);
        log.info("Session extended [id={}, newEnd={}, extendedCount={}]",
                sessionId, newEndTime, saved.getExtendedCount());
        messagingTemplate.convertAndSend("/topic/sessions/" + sessionId + "/extended",
                java.util.Map.of("newEndTime", newEndTime.toString(), "extendedCount", saved.getExtendedCount()));
        return buildResponse(saved);
    }

    @Override
    @Transactional
    public void autoCompleteExpiredSessions() {
        LocalDate today = LocalDate.now();
        LocalTime now   = LocalTime.now();
        List<Session> expired = sessionRepository.findExpiredSessions(today, now);
        for (Session s : expired) {
            s.setStatus(SessionStatus.COMPLETED);
            s.getRoom().setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(s.getRoom());
            sessionRepository.save(s);
            messagingTemplate.convertAndSend("/topic/sessions/" + s.getSessionId() + "/status",
                    SessionStatus.COMPLETED.name());
            log.info("Session auto-completed [id={}, doctor={}, room={}]",
                    s.getSessionId(), s.getDoctor().getFullName(), s.getRoom().getRoomNumber());
        }
        if (!expired.isEmpty()) log.info("Auto-completed {} expired session(s)", expired.size());
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Session findById(UUID id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", id));
    }

    private SessionResponse buildResponse(Session s) {
        long booked    = appointmentRepository.countActiveBySession(s.getSessionId());
        long completed = appointmentRepository.findBySessionSessionIdAndStatus(s.getSessionId(), AppointmentStatus.COMPLETED).size();
        long cancelled = appointmentRepository.findBySessionSessionIdAndStatus(s.getSessionId(), AppointmentStatus.CANCELLED).size();
        long noShow    = appointmentRepository.findBySessionSessionIdAndStatus(s.getSessionId(), AppointmentStatus.NO_SHOW).size();
        Queue queue    = queueRepository.findBySessionSessionId(s.getSessionId()).orElse(null);
        return SessionResponse.builder()
                .sessionId(s.getSessionId())
                .doctorId(s.getDoctor().getDoctorId()).doctorName(s.getDoctor().getFullName())
                .specialization(s.getDoctor().getSpecialization())
                .roomId(s.getRoom().getRoomId()).roomNumber(s.getRoom().getRoomNumber())
                .roomType(s.getRoom().getType().name())
                .floor(s.getRoom().getFloor() != null ? (int) s.getRoom().getFloor() : null)
                .date(s.getDate()).startTime(s.getStartTime()).endTime(s.getEndTime())
                .status(s.getStatus()).maxPatients(s.getMaxPatients())
                .bookedCount(booked).completedCount(completed)
                .cancelledCount(cancelled).noShowCount(noShow)
                .slotsRemaining(Math.max(s.getMaxPatients() - booked, 0))
                .currentQueueNumber(queue != null ? (int) queue.getCurrentNumber() : null)
                .lastCalledAt(queue != null ? queue.getLastCalledAt() : null)
                .createdAt(s.getCreatedAt()).updatedAt(s.getUpdatedAt())
                .build();
    }
}
