package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.response.*;
import com.ITP_IT_35.backend.entity.*;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import com.ITP_IT_35.backend.repository.*;
import com.ITP_IT_35.backend.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchServiceImpl implements SearchService {

    private final DoctorRepository       doctorRepository;
    private final PatientRepository      patientRepository;
    private final AppointmentRepository  appointmentRepository;
    private final SessionRepository      sessionRepository;
    private final PrescriptionRepository prescriptionRepository;

    @Override
    public SearchResponse search(String query, String type) {
        String t = (type == null || type.isBlank()) ? "ALL" : type.toUpperCase();
        String q = query == null ? "" : query.trim();
        log.debug("Search: query=[{}] type=[{}]", q, t);

        List<DoctorResponse>      doctors       = Collections.emptyList();
        List<PatientResponse>     patients      = Collections.emptyList();
        List<AppointmentResponse> appointments  = Collections.emptyList();
        List<SessionResponse>     sessions      = Collections.emptyList();
        List<PrescriptionResponse> prescriptions = Collections.emptyList();

        if (t.equals("ALL") || t.equals("DOCTOR")) {
            doctors = doctorRepository.searchByName(q)
                    .stream().map(this::mapDoctor).collect(Collectors.toList());
        }
        if (t.equals("ALL") || t.equals("PATIENT")) {
            patients = patientRepository.findAll().stream()
                    .filter(p -> matches(p.getFullName(), q) || matches(p.getEmail(), q))
                    .map(this::mapPatient).collect(Collectors.toList());
        }
        if (t.equals("ALL") || t.equals("APPOINTMENT")) {
            appointments = appointmentRepository.searchByPatient(q)
                    .stream().map(this::mapAppointment).collect(Collectors.toList());
        }
        if (t.equals("ALL") || t.equals("SESSION")) {
            sessions = sessionRepository.searchByDoctor(q)
                    .stream().map(this::mapSession).collect(Collectors.toList());
        }
        if (t.equals("ALL") || t.equals("PRESCRIPTION")) {
            prescriptions = prescriptionRepository.findAll().stream()
                    .filter(p -> matches(p.getPatient().getFullName(), q)
                              || matches(p.getDoctor().getFullName(), q))
                    .map(this::mapPrescription).collect(Collectors.toList());
        }

        int total = doctors.size() + patients.size() + appointments.size()
                  + sessions.size() + prescriptions.size();

        return SearchResponse.builder()
                .query(query)
                .doctors(doctors)
                .patients(patients)
                .appointments(appointments)
                .sessions(sessions)
                .prescriptions(prescriptions)
                .totalResults(total)
                .build();
    }

    private boolean matches(String value, String query) {
        if (value == null || query == null || query.isBlank()) return false;
        return value.toLowerCase().contains(query.toLowerCase());
    }

    private DoctorResponse mapDoctor(Doctor d) {
        return DoctorResponse.builder()
                .doctorId(d.getDoctorId()).fullName(d.getFullName()).email(d.getEmail())
                .nic(d.getNic()).specialization(d.getSpecialization())
                .contactNumber(d.getContactNumber()).yearsOfExperience(d.getYearsOfExperience())
                .licenseNumber(d.getLicenseNumber()).status(d.getStatus())
                .isActive(d.isActive()).createdAt(d.getCreatedAt()).build();
    }

    private PatientResponse mapPatient(com.ITP_IT_35.backend.entity.Patient p) {
        return PatientResponse.builder()
                .patientId(p.getPatientId()).fullName(p.getFullName()).email(p.getEmail())
                .contactNumber(p.getContactNumber()).dateOfBirth(p.getDateOfBirth())
                .gender(p.getGender()).address(p.getAddress()).bloodGroup(p.getBloodGroup())
                .isActive(p.isActive()).createdAt(p.getCreatedAt()).build();
    }

    private AppointmentResponse mapAppointment(Appointment a) {
        var s = a.getSession(); var d = s.getDoctor(); var r = s.getRoom();
        return AppointmentResponse.builder()
                .appointmentId(a.getAppointmentId()).queueNumber(a.getQueueNumber())
                .status(a.getStatus()).createdAt(a.getCreatedAt())
                .patientId(a.getPatient().getPatientId()).patientName(a.getPatient().getFullName())
                .sessionId(s.getSessionId()).sessionDate(s.getDate())
                .doctorName(d.getFullName()).specialization(d.getSpecialization())
                .roomNumber(r.getRoomNumber()).build();
    }

    private SessionResponse mapSession(Session s) {
        return SessionResponse.builder()
                .sessionId(s.getSessionId()).doctorId(s.getDoctor().getDoctorId())
                .doctorName(s.getDoctor().getFullName()).specialization(s.getDoctor().getSpecialization())
                .roomId(s.getRoom().getRoomId()).roomNumber(s.getRoom().getRoomNumber())
                .roomType(s.getRoom().getType().name()).date(s.getDate())
                .startTime(s.getStartTime()).endTime(s.getEndTime())
                .status(s.getStatus()).maxPatients(s.getMaxPatients())
                .createdAt(s.getCreatedAt()).build();
    }

    private PrescriptionResponse mapPrescription(Prescription p) {
        return PrescriptionResponse.builder()
                .prescriptionId(p.getPrescriptionId())
                .patientId(p.getPatient().getPatientId()).patientName(p.getPatient().getFullName())
                .doctorId(p.getDoctor().getDoctorId()).doctorName(p.getDoctor().getFullName())
                .sessionDate(p.getSession().getDate()).diagnosis(p.getDiagnosis())
                .notes(p.getNotes()).isDispensed(p.isDispensed()).createdAt(p.getCreatedAt()).build();
    }
}
