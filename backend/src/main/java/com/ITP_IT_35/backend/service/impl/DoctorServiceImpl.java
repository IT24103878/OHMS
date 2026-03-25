package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.request.DoctorRegistrationRequest;
import com.ITP_IT_35.backend.dto.request.PrescriptionCreateRequest;
import com.ITP_IT_35.backend.dto.request.SessionCreateRequest;
import com.ITP_IT_35.backend.dto.response.DoctorResponse;
import com.ITP_IT_35.backend.dto.response.PrescriptionResponse;
import com.ITP_IT_35.backend.dto.response.QueueResponse;
import com.ITP_IT_35.backend.dto.response.SessionResponse;
import com.ITP_IT_35.backend.entity.*;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import com.ITP_IT_35.backend.entity.enums.DoctorStatus;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;
import com.ITP_IT_35.backend.exception.BadRequestException;
import com.ITP_IT_35.backend.exception.ForbiddenException;
import com.ITP_IT_35.backend.exception.ResourceNotFoundException;
import com.ITP_IT_35.backend.repository.*;
import com.ITP_IT_35.backend.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository       doctorRepository;
    private final SessionRepository      sessionRepository;
    private final RoomRepository         roomRepository;
    private final AppointmentRepository  appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final QueueRepository        queueRepository;
    private final SimpMessagingTemplate  messagingTemplate;

    // ─────────────────────────────────────────────────────────────────────────
    // REGISTRATION
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public DoctorResponse register(DoctorRegistrationRequest request) {

        // Uniqueness checks
        if (doctorRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("A doctor with email '" + request.getEmail() + "' already exists.");
        }
        if (doctorRepository.existsByNic(request.getNic())) {
            throw new BadRequestException("A doctor with NIC '" + request.getNic() + "' already exists.");
        }
        if (doctorRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new BadRequestException("License number '" + request.getLicenseNumber() + "' is already registered.");
        }

        Doctor doctor = Doctor.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .nic(request.getNic())
                .specialization(request.getSpecialization())
                .contactNumber(request.getContactNumber())
                .yearsOfExperience(request.getYearsOfExperience())
                .licenseNumber(request.getLicenseNumber())
                .supabaseUid(request.getSupabaseUid())
                .status(DoctorStatus.PENDING)
                .isActive(true)
                .build();

        Doctor saved = doctorRepository.save(doctor);
        log.info("Doctor registered [id={}, email={}] — status: PENDING", saved.getDoctorId(), saved.getEmail());

        // Notify admin dashboard in real-time via WebSocket
        messagingTemplate.convertAndSend(
                "/topic/admin/doctor-pending",
                mapToResponse(saved)
        );

        return mapToResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PROFILE
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public DoctorResponse getProfile(UUID doctorId) {
        Doctor doctor = findDoctorById(doctorId);
        return mapToResponse(doctor);
    }

    @Override
    public String getEmailByNic(String nic) {
        return doctorRepository.findByNic(nic)
                .map(Doctor::getEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "NIC", nic));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN OPERATIONS
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public List<DoctorResponse> getAllDoctors() {
        return doctorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<DoctorResponse> getPendingDoctors() {
        return doctorRepository.findByStatus(DoctorStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DoctorResponse approveDoctor(UUID doctorId) {
        Doctor doctor = findDoctorById(doctorId);

        if (doctor.getStatus() == DoctorStatus.APPROVED) {
            throw new BadRequestException("Doctor is already approved.");
        }

        doctor.setStatus(DoctorStatus.APPROVED);
        Doctor saved = doctorRepository.save(doctor);
        log.info("Doctor APPROVED [id={}, email={}]", saved.getDoctorId(), saved.getEmail());

        // Notify the doctor's own topic (frontend can listen for approval)
        messagingTemplate.convertAndSend(
                "/topic/doctor/" + doctorId + "/status",
                mapToResponse(saved)
        );

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public DoctorResponse rejectDoctor(UUID doctorId, String reason) {
        Doctor doctor = findDoctorById(doctorId);

        if (doctor.getStatus() == DoctorStatus.REJECTED) {
            throw new BadRequestException("Doctor is already rejected.");
        }

        doctor.setStatus(DoctorStatus.REJECTED);
        Doctor saved = doctorRepository.save(doctor);
        log.info("Doctor REJECTED [id={}, email={}, reason={}]",
                saved.getDoctorId(), saved.getEmail(), reason);

        messagingTemplate.convertAndSend(
                "/topic/doctor/" + doctorId + "/status",
                mapToResponse(saved)
        );

        return mapToResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SESSION MANAGEMENT
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public SessionResponse createSession(UUID doctorId, SessionCreateRequest request) {

        // Validate time order
        request.validate();

        // Doctor must be APPROVED
        Doctor doctor = findDoctorById(doctorId);
        if (doctor.getStatus() != DoctorStatus.APPROVED) {
            throw new ForbiddenException("Only approved doctors can create sessions.");
        }

        // Room must exist
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", request.getRoomId()));

        // Check for room scheduling conflicts
        List<Session> conflicts = sessionRepository.findConflictingSessions(
                request.getRoomId(),
                request.getDate(),
                request.getStartTime(),
                request.getEndTime()
        );
        if (!conflicts.isEmpty()) {
            throw new BadRequestException(
                    "Room " + room.getRoomNumber() + " is already booked during this time slot.");
        }

        // Create session
        Session session = Session.builder()
                .doctor(doctor)
                .room(room)
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .maxPatients(request.getMaxPatients())
                .status(SessionStatus.UPCOMING)
                .build();

        Session saved = sessionRepository.save(session);

        // Automatically create a Queue entry for this session (starts at 0)
        Queue queue = Queue.builder()
                .session(saved)
                .currentNumber((short) 0)
                .lastUpdated(OffsetDateTime.now())
                .build();
        queueRepository.save(queue);

        log.info("Session created [id={}, doctor={}, room={}, date={}]",
                saved.getSessionId(), doctorId, room.getRoomNumber(), request.getDate());

        return mapToSessionResponse(saved, 0L, 0L, 0L, 0L, null, null);
    }

    @Override
    public List<SessionResponse> getMySessions(UUID doctorId, SessionStatus status) {
        List<Session> sessions = (status == null)
                ? sessionRepository.findByDoctorDoctorId(doctorId)
                : sessionRepository.findByDoctorDoctorIdAndStatus(doctorId, status);

        return sessions.stream()
                .map(s -> buildSessionResponseWithCounts(s, doctorId))
                .collect(Collectors.toList());
    }

    @Override
    public List<SessionResponse> getUpcomingSessions(UUID doctorId) {
        return sessionRepository.findUpcomingByDoctor(doctorId, LocalDate.now())
                .stream()
                .map(s -> buildSessionResponseWithCounts(s, doctorId))
                .collect(Collectors.toList());
    }

    @Override
    public List<SessionResponse> getActiveSessions(UUID doctorId) {
        return sessionRepository.findByDoctorDoctorIdAndStatus(doctorId, SessionStatus.ACTIVE)
                .stream()
                .map(s -> buildSessionResponseWithCounts(s, doctorId))
                .collect(Collectors.toList());
    }

    @Override
    public SessionResponse getSessionById(UUID doctorId, UUID sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", sessionId));

        if (!session.getDoctor().getDoctorId().equals(doctorId)) {
            throw new ForbiddenException("You do not have access to this session.");
        }

        return buildSessionResponseWithCounts(session, doctorId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PRESCRIPTION MANAGEMENT
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public PrescriptionResponse createPrescription(UUID doctorId, PrescriptionCreateRequest request) {

        Doctor doctor = findDoctorById(doctorId);

        // Validate session belongs to this doctor
        Session session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", request.getSessionId()));

        if (!session.getDoctor().getDoctorId().equals(doctorId)) {
            throw new ForbiddenException("You can only create prescriptions for your own sessions.");
        }

        // Validate patient exists
        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Appointment", "id", request.getAppointmentId()));
        }

        // Find patient via appointment or directly
        Patient patient = (appointment != null)
                ? appointment.getPatient()
                : appointmentRepository
                        .findBySessionSessionIdAndPatientPatientId(
                                request.getSessionId(), request.getPatientId())
                        .map(Appointment::getPatient)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Patient appointment not found in this session."));

        // Build prescription
        Prescription prescription = Prescription.builder()
                .doctor(doctor)
                .patient(patient)
                .session(session)
                .appointment(appointment)
                .diagnosis(request.getDiagnosis())
                .notes(request.getNotes())
                .isDispensed(false)
                .build();

        // Build medicine line items
        List<PrescriptionItem> items = request.getMedicines().stream()
                .map(med -> PrescriptionItem.builder()
                        .prescription(prescription)
                        .medicineName(med.getMedicineName())
                        .dosage(med.getDosage())
                        .frequency(med.getFrequency())
                        .duration(med.getDuration())
                        .quantity(med.getQuantity())
                        .instructions(med.getInstructions())
                        .build())
                .collect(Collectors.toList());

        prescription.setItems(items);

        Prescription saved = prescriptionRepository.save(prescription);
        log.info("Prescription created [id={}, doctor={}, patient={}]",
                saved.getPrescriptionId(), doctorId, patient.getPatientId());

        return mapToPrescriptionResponse(saved);
    }

    @Override
    public List<PrescriptionResponse> getMyPrescriptions(UUID doctorId) {
        return prescriptionRepository.findByDoctorWithDetails(doctorId)
                .stream()
                .map(this::mapToPrescriptionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PrescriptionResponse getPrescriptionById(UUID doctorId, UUID prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", prescriptionId));

        if (!prescription.getDoctor().getDoctorId().equals(doctorId)) {
            throw new ForbiddenException("You do not have access to this prescription.");
        }

        return mapToPrescriptionResponse(prescription);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LIVE QUEUE
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public QueueResponse getQueue(UUID doctorId, UUID sessionId) {
        Session session = getOwnedSession(doctorId, sessionId);
        Queue   queue   = getQueueForSession(sessionId);
        return buildQueueResponse(queue, session);
    }

    @Override
    @Transactional
    public QueueResponse advanceQueue(UUID doctorId, UUID sessionId) {
        Session session = getOwnedSession(doctorId, sessionId);

        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new BadRequestException("Queue can only be advanced for ACTIVE sessions.");
        }

        Queue queue = getQueueForSession(sessionId);

        short nextNumber = (short) (queue.getCurrentNumber() + 1);
        if (nextNumber > session.getMaxPatients()) {
            throw new BadRequestException("Queue has already reached max patients for this session.");
        }

        OffsetDateTime now = OffsetDateTime.now();
        queue.setCurrentNumber(nextNumber);
        queue.setLastCalledAt(now);
        queue.setLastUpdated(now);
        queueRepository.save(queue);

        log.info("Queue advanced [session={}, number={}]", sessionId, nextNumber);

        QueueResponse response = buildQueueResponse(queue, session);

        // Broadcast to all subscribers (doctors, patients, displays)
        messagingTemplate.convertAndSend(
                "/topic/queue/" + sessionId,
                response
        );

        return response;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    private Doctor findDoctorById(UUID doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", doctorId));
    }

    private Session getOwnedSession(UUID doctorId, UUID sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", sessionId));
        if (!session.getDoctor().getDoctorId().equals(doctorId)) {
            throw new ForbiddenException("You do not have access to this session.");
        }
        return session;
    }

    private Queue getQueueForSession(UUID sessionId) {
        return queueRepository.findBySessionSessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Queue", "sessionId", sessionId));
    }

    // ── Mapping helpers ──────────────────────────────────────────────────────

    private DoctorResponse mapToResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .doctorId(doctor.getDoctorId())
                .fullName(doctor.getFullName())
                .email(doctor.getEmail())
                .nic(doctor.getNic())
                .specialization(doctor.getSpecialization())
                .contactNumber(doctor.getContactNumber())
                .yearsOfExperience(doctor.getYearsOfExperience())
                .licenseNumber(doctor.getLicenseNumber())
                .profileImageUrl(doctor.getProfileImageUrl())
                .status(doctor.getStatus())
                .isActive(doctor.isActive())
                .createdAt(doctor.getCreatedAt())
                .updatedAt(doctor.getUpdatedAt())
                .build();
    }

    private SessionResponse buildSessionResponseWithCounts(Session session, UUID doctorId) {
        UUID sessionId = session.getSessionId();

        long booked    = appointmentRepository.countActiveBySession(sessionId);
        long completed = appointmentRepository
                .findBySessionSessionIdAndStatus(sessionId, AppointmentStatus.COMPLETED).size();
        long cancelled = appointmentRepository
                .findBySessionSessionIdAndStatus(sessionId, AppointmentStatus.CANCELLED).size();
        long noShow    = appointmentRepository
                .findBySessionSessionIdAndStatus(sessionId, AppointmentStatus.NO_SHOW).size();

        // Live queue snapshot (null-safe)
        Queue queue = queueRepository.findBySessionSessionId(sessionId).orElse(null);
        Integer currentQueueNumber = (queue != null) ? (int) queue.getCurrentNumber() : null;
        OffsetDateTime lastCalledAt = (queue != null) ? queue.getLastCalledAt() : null;

        return mapToSessionResponse(session, booked, completed, cancelled, noShow,
                currentQueueNumber, lastCalledAt);
    }

    private SessionResponse mapToSessionResponse(Session session,
                                                  long booked,
                                                  long completed,
                                                  long cancelled,
                                                  long noShow,
                                                  Integer currentQueueNumber,
                                                  OffsetDateTime lastCalledAt) {
        Room   room   = session.getRoom();
        Doctor doctor = session.getDoctor();
        long   slots  = session.getMaxPatients() - booked;

        return SessionResponse.builder()
                .sessionId(session.getSessionId())
                .doctorId(doctor.getDoctorId())
                .doctorName(doctor.getFullName())
                .specialization(doctor.getSpecialization())
                .roomId(room.getRoomId())
                .roomNumber(room.getRoomNumber())
                .roomType(room.getType().name())
                .floor(room.getFloor() != null ? (int) room.getFloor() : null)
                .date(session.getDate())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .status(session.getStatus())
                .maxPatients(session.getMaxPatients())
                .bookedCount(booked)
                .completedCount(completed)
                .cancelledCount(cancelled)
                .noShowCount(noShow)
                .slotsRemaining(Math.max(slots, 0))
                .currentQueueNumber(currentQueueNumber)
                .lastCalledAt(lastCalledAt)
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }

    private PrescriptionResponse mapToPrescriptionResponse(Prescription p) {
        List<PrescriptionResponse.PrescriptionItemResponse> items =
                (p.getItems() == null) ? List.of() :
                p.getItems().stream()
                        .map(item -> PrescriptionResponse.PrescriptionItemResponse.builder()
                                .itemId(item.getItemId())
                                .medicineName(item.getMedicineName())
                                .dosage(item.getDosage())
                                .frequency(item.getFrequency())
                                .duration(item.getDuration())
                                .quantity(item.getQuantity())
                                .instructions(item.getInstructions())
                                .build())
                        .collect(Collectors.toList());

        return PrescriptionResponse.builder()
                .prescriptionId(p.getPrescriptionId())
                .patientId(p.getPatient().getPatientId())
                .patientName(p.getPatient().getFullName())
                .patientEmail(p.getPatient().getEmail())
                .patientContact(p.getPatient().getContactNumber())
                .doctorId(p.getDoctor().getDoctorId())
                .doctorName(p.getDoctor().getFullName())
                .specialization(p.getDoctor().getSpecialization())
                .sessionId(p.getSession().getSessionId())
                .sessionDate(p.getSession().getDate())
                .appointmentId(p.getAppointment() != null
                        ? p.getAppointment().getAppointmentId() : null)
                .diagnosis(p.getDiagnosis())
                .notes(p.getNotes())
                .isDispensed(p.isDispensed())
                .medicines(items)
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private QueueResponse buildQueueResponse(Queue queue, Session session) {
        long totalBooked = appointmentRepository.countActiveBySession(session.getSessionId());
        long remaining   = Math.max(totalBooked - queue.getCurrentNumber(), 0);

        return QueueResponse.builder()
                .queueId(queue.getQueueId())
                .currentNumber(queue.getCurrentNumber())
                .lastCalledAt(queue.getLastCalledAt())
                .lastUpdated(queue.getLastUpdated())
                .sessionId(session.getSessionId())
                .sessionDate(session.getDate())
                .sessionStartTime(session.getStartTime())
                .sessionEndTime(session.getEndTime())
                .sessionStatus(session.getStatus().name())
                .maxPatients(session.getMaxPatients())
                .doctorId(session.getDoctor().getDoctorId())
                .doctorName(session.getDoctor().getFullName())
                .specialization(session.getDoctor().getSpecialization())
                .roomNumber(session.getRoom().getRoomNumber())
                .roomType(session.getRoom().getType().name())
                .floor(session.getRoom().getFloor() != null
                        ? (int) session.getRoom().getFloor() : null)
                .totalBooked(totalBooked)
                .remaining(remaining)
                .build();
    }
}
