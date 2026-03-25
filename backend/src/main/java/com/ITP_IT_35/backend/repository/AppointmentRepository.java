package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Appointment;
import com.ITP_IT_35.backend.entity.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatientPatientId(UUID patientId);

    List<Appointment> findBySessionSessionId(UUID sessionId);

    List<Appointment> findBySessionSessionIdAndStatus(UUID sessionId, AppointmentStatus status);

    Optional<Appointment> findBySessionSessionIdAndPatientPatientId(UUID sessionId, UUID patientId);

    // Next available queue number in a session
    @Query("SELECT COALESCE(MAX(a.queueNumber), 0) + 1 FROM Appointment a WHERE a.session.sessionId = :sessionId AND a.status != 'CANCELLED'")
    int getNextQueueNumber(@Param("sessionId") UUID sessionId);

    // Patient count per session (excluding cancelled / no-show)
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.session.sessionId = :sessionId AND a.status NOT IN ('CANCELLED', 'NO_SHOW')")
    long countActiveBySession(@Param("sessionId") UUID sessionId);

    boolean existsBySessionSessionIdAndPatientPatientId(UUID sessionId, UUID patientId);

    // Confirmed appointments for main queue ordered by queue number
    List<Appointment> findBySessionSessionIdAndStatusOrderByQueueNumberAsc(
            UUID sessionId, AppointmentStatus status);

    // Appointments for reminder email — booked/confirmed for tomorrow
    @Query("""
        SELECT a FROM Appointment a
        WHERE a.session.date = :date
          AND a.status IN ('BOOKED', 'CONFIRMED')
    """)
    List<Appointment> findBySessionDateAndActiveStatuses(@Param("date") java.time.LocalDate date);

    // All appointments for a session ordered by queue number
    @Query("SELECT a FROM Appointment a WHERE a.session.sessionId = :sessionId ORDER BY a.queueNumber ASC")
    List<Appointment> findBySessionOrderedByQueue(@Param("sessionId") UUID sessionId);

    // All appointments for a patient with session details eagerly loaded
    @Query("""
        SELECT a FROM Appointment a
        LEFT JOIN FETCH a.session s
        LEFT JOIN FETCH s.doctor
        LEFT JOIN FETCH s.room
        WHERE a.patient.patientId = :patientId
        ORDER BY s.date DESC
    """)
    List<Appointment> findByPatientWithDetails(@Param("patientId") UUID patientId);

    // Search appointments by patient name or email
    @Query("""
        SELECT a FROM Appointment a
        JOIN a.patient p
        WHERE LOWER(p.fullName) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(p.email)    LIKE LOWER(CONCAT('%', :term, '%'))
        ORDER BY a.createdAt DESC
    """)
    List<Appointment> searchByPatient(@Param("term") String term);
}
