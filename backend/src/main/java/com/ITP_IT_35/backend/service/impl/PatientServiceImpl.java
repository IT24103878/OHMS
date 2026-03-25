package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.request.PatientRegistrationRequest;
import com.ITP_IT_35.backend.dto.response.AppointmentResponse;
import com.ITP_IT_35.backend.dto.response.PatientResponse;
import com.ITP_IT_35.backend.entity.Appointment;
import com.ITP_IT_35.backend.entity.Patient;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import com.ITP_IT_35.backend.exception.BadRequestException;
import com.ITP_IT_35.backend.exception.ResourceNotFoundException;
import com.ITP_IT_35.backend.repository.AppointmentRepository;
import com.ITP_IT_35.backend.repository.PatientRepository;
import com.ITP_IT_35.backend.service.PatientService;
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
public class PatientServiceImpl implements PatientService {

    private final PatientRepository     patientRepository;
    private final AppointmentRepository appointmentRepository;

    @Override
    @Transactional
    public PatientResponse register(PatientRegistrationRequest request) {
        if (patientRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' is already registered.");
        }
        Patient patient = Patient.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .contactNumber(request.getContactNumber())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .address(request.getAddress())
                .bloodGroup(request.getBloodGroup())
                .supabaseUid(request.getSupabaseUid())
                .isActive(true)
                .build();
        Patient saved = patientRepository.save(patient);
        log.info("Patient registered [id={}, email={}]", saved.getPatientId(), saved.getEmail());
        return mapToResponse(saved);
    }

    @Override
    public PatientResponse getById(UUID patientId) {
        return mapToResponse(findById(patientId));
    }

    @Override
    public PatientResponse getBySupabaseUid(UUID supabaseUid) {
        return mapToResponse(
                patientRepository.findBySupabaseUid(supabaseUid)
                        .orElseThrow(() -> new ResourceNotFoundException("Patient", "supabaseUid", supabaseUid)));
    }

    @Override
    public List<PatientResponse> getAll() {
        return patientRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PatientResponse update(UUID patientId, PatientRegistrationRequest request) {
        Patient patient = findById(patientId);
        if (request.getFullName()      != null) patient.setFullName(request.getFullName());
        if (request.getContactNumber() != null) patient.setContactNumber(request.getContactNumber());
        if (request.getDateOfBirth()   != null) patient.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender()        != null) patient.setGender(request.getGender());
        if (request.getAddress()       != null) patient.setAddress(request.getAddress());
        if (request.getBloodGroup()    != null) patient.setBloodGroup(request.getBloodGroup());
        return mapToResponse(patientRepository.save(patient));
    }

    @Override
    public List<AppointmentResponse> getAppointments(UUID patientId) {
        findById(patientId); // existence check
        return appointmentRepository.findByPatientWithDetails(patientId)
                .stream()
                .map(this::mapToAppointmentResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AppointmentResponse confirmAppointment(UUID appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));

        if (appt.getStatus() == AppointmentStatus.CONFIRMED) {
            throw new BadRequestException("Appointment is already confirmed.");
        }
        if (appt.getStatus() != AppointmentStatus.BOOKED) {
            throw new BadRequestException("Only BOOKED appointments can be confirmed.");
        }

        appt.setStatus(AppointmentStatus.CONFIRMED);
        appt.setConfirmedAt(OffsetDateTime.now());
        Appointment saved = appointmentRepository.save(appt);
        log.info("Appointment confirmed [id={}]", appointmentId);
        return mapToAppointmentResponse(saved);
    }

    // ── Mappers ──────────────────────────────────────────────────────────────

    private Patient findById(UUID id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));
    }

    private PatientResponse mapToResponse(Patient p) {
        return PatientResponse.builder()
                .patientId(p.getPatientId())
                .fullName(p.getFullName())
                .email(p.getEmail())
                .contactNumber(p.getContactNumber())
                .dateOfBirth(p.getDateOfBirth())
                .gender(p.getGender())
                .address(p.getAddress())
                .bloodGroup(p.getBloodGroup())
                .isActive(p.isActive())
                .createdAt(p.getCreatedAt())
                .build();
    }

    private AppointmentResponse mapToAppointmentResponse(Appointment a) {
        var s  = a.getSession();
        var d  = s.getDoctor();
        var r  = s.getRoom();
        var py = a.getPayment();
        return AppointmentResponse.builder()
                .appointmentId(a.getAppointmentId())
                .queueNumber(a.getQueueNumber())
                .status(a.getStatus())
                .bookedVia(a.getBookedVia())
                .notes(a.getNotes())
                .confirmedAt(a.getConfirmedAt())
                .createdAt(a.getCreatedAt())
                .patientId(a.getPatient().getPatientId())
                .patientName(a.getPatient().getFullName())
                .patientEmail(a.getPatient().getEmail())
                .patientContact(a.getPatient().getContactNumber())
                .sessionId(s.getSessionId())
                .sessionDate(s.getDate())
                .sessionStartTime(s.getStartTime())
                .sessionEndTime(s.getEndTime())
                .sessionStatus(s.getStatus().name())
                .doctorId(d.getDoctorId())
                .doctorName(d.getFullName())
                .specialization(d.getSpecialization())
                .roomNumber(r.getRoomNumber())
                .roomType(r.getType().name())
                .paymentId(py != null ? py.getPaymentId() : null)
                .paymentStatus(py != null ? py.getStatus().name() : null)
                .paymentMethod(py != null && py.getPaymentMethod() != null ? py.getPaymentMethod().name() : null)
                .amount(py != null ? py.getAmount() : null)
                .build();
    }
}
