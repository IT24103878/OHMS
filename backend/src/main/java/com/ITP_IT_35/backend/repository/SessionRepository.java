package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Session;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {

    // All sessions for a doctor
    List<Session> findByDoctorDoctorId(UUID doctorId);

    // Doctor's sessions filtered by status
    List<Session> findByDoctorDoctorIdAndStatus(UUID doctorId, SessionStatus status);

    // Doctor's sessions on a specific date
    List<Session> findByDoctorDoctorIdAndDate(UUID doctorId, LocalDate date);

    // Doctor's sessions from today onwards
    @Query("SELECT s FROM Session s WHERE s.doctor.doctorId = :doctorId AND s.date >= :fromDate ORDER BY s.date, s.startTime")
    List<Session> findUpcomingByDoctor(@Param("doctorId") UUID doctorId, @Param("fromDate") LocalDate fromDate);

    // Sessions on a specific date
    List<Session> findByDate(LocalDate date);

    // Active sessions (for live queue display)
    List<Session> findByStatus(SessionStatus status);

    // Check room availability on a date/time overlap
    @Query("""
        SELECT s FROM Session s
        WHERE s.room.roomId = :roomId
          AND s.date        = :date
          AND s.status NOT IN ('CANCELLED', 'COMPLETED')
          AND (s.startTime < :endTime AND s.endTime > :startTime)
    """)
    List<Session> findConflictingSessions(
            @Param("roomId")    UUID roomId,
            @Param("date")      LocalDate date,
            @Param("startTime") java.time.LocalTime startTime,
            @Param("endTime")   java.time.LocalTime endTime);

    // Sessions that have passed their end time but are still UPCOMING or ACTIVE
    @Query("""
        SELECT s FROM Session s
        WHERE s.status IN ('UPCOMING', 'ACTIVE')
          AND (s.date < :today
               OR (s.date = :today AND s.endTime <= :now))
    """)
    List<Session> findExpiredSessions(@Param("today") java.time.LocalDate today,
                                       @Param("now")   java.time.LocalTime  now);

    // All sessions with status in a set of statuses
    @Query("SELECT s FROM Session s WHERE s.status IN :statuses ORDER BY s.date, s.startTime")
    List<Session> findByStatusIn(@Param("statuses") java.util.List<com.ITP_IT_35.backend.entity.enums.SessionStatus> statuses);

    // Search sessions by doctor name or specialization
    @Query("""
        SELECT s FROM Session s
        JOIN s.doctor d
        WHERE LOWER(d.fullName)      LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(d.specialization) LIKE LOWER(CONCAT('%', :term, '%'))
        ORDER BY s.date DESC
    """)
    List<Session> searchByDoctor(@Param("term") String term);

    // All sessions for a given room
    List<Session> findByRoomRoomId(UUID roomId);

    // Sessions for a doctor between two dates
    @Query("SELECT s FROM Session s WHERE s.doctor.doctorId = :doctorId AND s.date BETWEEN :from AND :to ORDER BY s.date")
    List<Session> findByDoctorAndDateRange(@Param("doctorId") UUID doctorId,
                                            @Param("from") java.time.LocalDate from,
                                            @Param("to")   java.time.LocalDate to);
}
