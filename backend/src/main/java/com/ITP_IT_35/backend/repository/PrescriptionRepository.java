package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {

    List<Prescription> findByDoctorDoctorId(UUID doctorId);

    List<Prescription> findByPatientPatientId(UUID patientId);

    List<Prescription> findBySessionSessionId(UUID sessionId);

    Optional<Prescription> findByAppointmentAppointmentId(UUID appointmentId);

    // All prescriptions for a doctor with patient + session eagerly loaded
    @Query("""
        SELECT p FROM Prescription p
        LEFT JOIN FETCH p.patient
        LEFT JOIN FETCH p.session
        LEFT JOIN FETCH p.items
        WHERE p.doctor.doctorId = :doctorId
        ORDER BY p.createdAt DESC
    """)
    List<Prescription> findByDoctorWithDetails(@Param("doctorId") UUID doctorId);

    // Undispensed prescriptions (pharmacy view)
    List<Prescription> findByIsDispensedFalse();
}
