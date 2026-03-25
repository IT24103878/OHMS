package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.request.DoctorRegistrationRequest;
import com.ITP_IT_35.backend.dto.request.PrescriptionCreateRequest;
import com.ITP_IT_35.backend.dto.request.SessionCreateRequest;
import com.ITP_IT_35.backend.dto.response.DoctorResponse;
import com.ITP_IT_35.backend.dto.response.PrescriptionResponse;
import com.ITP_IT_35.backend.dto.response.QueueResponse;
import com.ITP_IT_35.backend.dto.response.SessionResponse;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;

import java.util.List;
import java.util.UUID;

public interface DoctorService {

    // ── Registration ────────────────────────────────────────────────

    /**
     * Doctor self-registration. Status is set to PENDING.
     * Admin must approve before the doctor can log in and create sessions.
     */
    DoctorResponse register(DoctorRegistrationRequest request);


    // ── Profile ─────────────────────────────────────────────────────

    /** Get the authenticated doctor's own profile by their local DB UUID. */
    DoctorResponse getProfile(UUID doctorId);

    /** Lookup a doctor's email by their NIC (used by frontend for NIC-based Supabase login). */
    String getEmailByNic(String nic);


    // ── Admin operations ────────────────────────────────────────────

    /** Returns all doctors regardless of status (admin view). */
    List<DoctorResponse> getAllDoctors();

    /** Returns only doctors with status = PENDING (admin approval queue). */
    List<DoctorResponse> getPendingDoctors();

    /** Approve a pending doctor — changes status to APPROVED. */
    DoctorResponse approveDoctor(UUID doctorId);

    /** Reject a pending doctor — changes status to REJECTED. */
    DoctorResponse rejectDoctor(UUID doctorId, String reason);


    // ── Session management ──────────────────────────────────────────

    /**
     * Create a new session for the given doctor.
     * Validates: room availability, no time overlap, doctor is APPROVED.
     * Also creates an empty Queue row for the session.
     */
    SessionResponse createSession(UUID doctorId, SessionCreateRequest request);

    /**
     * Returns sessions for the given doctor, optionally filtered by status.
     * Pass null to return all sessions.
     */
    List<SessionResponse> getMySessions(UUID doctorId, SessionStatus status);

    /** Convenience: returns only UPCOMING sessions for the doctor. */
    List<SessionResponse> getUpcomingSessions(UUID doctorId);

    /** Convenience: returns only ACTIVE sessions for the doctor. */
    List<SessionResponse> getActiveSessions(UUID doctorId);

    /**
     * Returns a single session by ID.
     * Throws ForbiddenException if the session does not belong to the doctor.
     */
    SessionResponse getSessionById(UUID doctorId, UUID sessionId);


    // ── Prescription management ─────────────────────────────────────

    /**
     * Create a prescription (with medicine line items) for a patient in a session.
     * Only the doctor who owns the session may create the prescription.
     */
    PrescriptionResponse createPrescription(UUID doctorId, PrescriptionCreateRequest request);

    /** Returns all prescriptions written by the given doctor (most recent first). */
    List<PrescriptionResponse> getMyPrescriptions(UUID doctorId);

    /** Returns a single prescription by ID (doctor must own it). */
    PrescriptionResponse getPrescriptionById(UUID doctorId, UUID prescriptionId);


    // ── Live queue ──────────────────────────────────────────────────

    /**
     * Returns the live queue state for a specific session.
     * Only the doctor who owns the session may view this.
     */
    QueueResponse getQueue(UUID doctorId, UUID sessionId);

    /**
     * Advances the queue by 1 (calls the next patient).
     * Broadcasts the new state via WebSocket to /topic/queue/{sessionId}.
     * Only the doctor who owns the session may call this.
     */
    QueueResponse advanceQueue(UUID doctorId, UUID sessionId);
}
