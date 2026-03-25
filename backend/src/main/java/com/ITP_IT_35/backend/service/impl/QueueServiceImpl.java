package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.response.DualQueueResponse;
import com.ITP_IT_35.backend.entity.*;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;
import com.ITP_IT_35.backend.exception.BadRequestException;
import com.ITP_IT_35.backend.exception.ResourceNotFoundException;
import com.ITP_IT_35.backend.repository.*;
import com.ITP_IT_35.backend.service.QueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QueueServiceImpl implements QueueService {

    private final QueueRepository       queueRepository;
    private final SessionRepository     sessionRepository;
    private final AppointmentRepository appointmentRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public DualQueueResponse getQueue(UUID sessionId) {
        Session session = findSession(sessionId);
        Queue   queue   = findQueue(sessionId);
        return buildResponse(queue, session);
    }

    @Override
    @Transactional
    public DualQueueResponse advanceMainQueue(UUID sessionId) {
        Session session = findSession(sessionId);
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new BadRequestException("Queue can only be advanced for ACTIVE sessions.");
        }
        Queue queue = findQueue(sessionId);

        // Find next CONFIRMED appointment above current number (ordered by queue_number)
        List<Appointment> confirmed = appointmentRepository
                .findBySessionSessionIdAndStatusOrderByQueueNumberAsc(sessionId, AppointmentStatus.CONFIRMED)
                .stream()
                .filter(a -> a.getQueueNumber() > queue.getCurrentNumber())
                .collect(Collectors.toList());

        if (!confirmed.isEmpty()) {
            // Advance main queue
            short next = confirmed.get(0).getQueueNumber();
            queue.setCurrentNumber(next);
            queue.setLastCalledAt(OffsetDateTime.now());
            queue.setLastUpdated(OffsetDateTime.now());
            log.info("Main queue advanced [session={}, number={}]", sessionId, next);
        } else {
            // Main queue exhausted → switch to waiting queue
            queue.setInWaitingQueue(true);
            queue.setLastUpdated(OffsetDateTime.now());
            log.info("Main queue exhausted, switching to waiting queue [session={}]", sessionId);

            // Auto-advance waiting queue to its first patient
            List<Appointment> waiting = appointmentRepository
                    .findBySessionSessionIdAndStatusOrderByQueueNumberAsc(sessionId, AppointmentStatus.BOOKED)
                    .stream()
                    .filter(a -> a.getQueueNumber() > queue.getWaitingCurrentNumber())
                    .collect(Collectors.toList());
            if (!waiting.isEmpty()) {
                short next = waiting.get(0).getQueueNumber();
                queue.setWaitingCurrentNumber(next);
                queue.setLastCalledAt(OffsetDateTime.now());
                log.info("Waiting queue started [session={}, number={}]", sessionId, next);
            }
        }

        Queue saved = queueRepository.save(queue);
        DualQueueResponse response = buildResponse(saved, session);
        messagingTemplate.convertAndSend("/topic/queue/" + sessionId, response);
        return response;
    }

    @Override
    @Transactional
    public DualQueueResponse advanceWaitingQueue(UUID sessionId) {
        Session session = findSession(sessionId);
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new BadRequestException("Session is not active.");
        }
        Queue queue = findQueue(sessionId);

        List<Appointment> waiting = appointmentRepository
                .findBySessionSessionIdAndStatusOrderByQueueNumberAsc(sessionId, AppointmentStatus.BOOKED)
                .stream()
                .filter(a -> a.getQueueNumber() > queue.getWaitingCurrentNumber())
                .collect(Collectors.toList());

        if (waiting.isEmpty()) {
            throw new BadRequestException("Waiting queue is exhausted.");
        }

        short next = waiting.get(0).getQueueNumber();
        queue.setWaitingCurrentNumber(next);
        queue.setLastCalledAt(OffsetDateTime.now());
        queue.setLastUpdated(OffsetDateTime.now());
        Queue saved = queueRepository.save(queue);

        log.info("Waiting queue advanced [session={}, number={}]", sessionId, next);
        DualQueueResponse response = buildResponse(saved, session);
        messagingTemplate.convertAndSend("/topic/queue/" + sessionId, response);
        return response;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Session findSession(UUID id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", id));
    }

    private Queue findQueue(UUID sessionId) {
        return queueRepository.findBySessionSessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Queue", "sessionId", sessionId));
    }

    private DualQueueResponse buildResponse(Queue queue, Session session) {
        UUID sessionId = session.getSessionId();

        List<Appointment> confirmed = appointmentRepository
                .findBySessionSessionIdAndStatusOrderByQueueNumberAsc(sessionId, AppointmentStatus.CONFIRMED);
        List<Appointment> booked = appointmentRepository
                .findBySessionSessionIdAndStatusOrderByQueueNumberAsc(sessionId, AppointmentStatus.BOOKED);

        long confirmedWaiting = confirmed.stream()
                .filter(a -> a.getQueueNumber() > queue.getCurrentNumber()).count();
        long unconfirmedWaiting = booked.stream()
                .filter(a -> a.getQueueNumber() > queue.getWaitingCurrentNumber()).count();

        List<Integer> upcomingMain = confirmed.stream()
                .filter(a -> a.getQueueNumber() > queue.getCurrentNumber())
                .sorted(Comparator.comparingInt(Appointment::getQueueNumber))
                .limit(5).map(a -> (int) a.getQueueNumber()).collect(Collectors.toList());

        List<Integer> upcomingWaiting = booked.stream()
                .filter(a -> a.getQueueNumber() > queue.getWaitingCurrentNumber())
                .sorted(Comparator.comparingInt(Appointment::getQueueNumber))
                .limit(5).map(a -> (int) a.getQueueNumber()).collect(Collectors.toList());

        return DualQueueResponse.builder()
                .queueId(queue.getQueueId())
                .currentNumber(queue.getCurrentNumber())
                .waitingCurrentNumber(queue.getWaitingCurrentNumber())
                .isInWaitingQueue(queue.isInWaitingQueue())
                .lastCalledAt(queue.getLastCalledAt()).lastUpdated(queue.getLastUpdated())
                .sessionId(session.getSessionId()).sessionDate(session.getDate())
                .sessionStartTime(session.getStartTime()).sessionEndTime(session.getEndTime())
                .sessionStatus(session.getStatus().name()).maxPatients(session.getMaxPatients())
                .doctorId(session.getDoctor().getDoctorId()).doctorName(session.getDoctor().getFullName())
                .specialization(session.getDoctor().getSpecialization())
                .roomNumber(session.getRoom().getRoomNumber()).roomType(session.getRoom().getType().name())
                .floor(session.getRoom().getFloor() != null ? (int) session.getRoom().getFloor() : null)
                .confirmedWaiting(confirmedWaiting).unconfirmedWaiting(unconfirmedWaiting)
                .upcomingMainQueueNumbers(upcomingMain).upcomingWaitingQueueNumbers(upcomingWaiting)
                .build();
    }
}
