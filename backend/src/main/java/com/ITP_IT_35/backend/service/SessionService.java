package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.request.SessionCreateRequest;
import com.ITP_IT_35.backend.dto.response.SessionResponse;
import com.ITP_IT_35.backend.entity.enums.SessionStatus;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface SessionService {
    /** Admin creates a session for any doctor. */
    SessionResponse createForAdmin(UUID doctorId, SessionCreateRequest request);
    SessionResponse getById(UUID sessionId);
    List<SessionResponse> getAll();
    List<SessionResponse> getByStatus(SessionStatus status);
    /** Returns all UPCOMING + ACTIVE sessions (for the live queue dashboard). */
    List<SessionResponse> getActiveSessions();
    SessionResponse updateStatus(UUID sessionId, SessionStatus newStatus);
    /** Extend a session's end time. Both doctor and admin can call this. */
    SessionResponse extendSession(UUID sessionId, LocalTime newEndTime);
    /** Called by the scheduler — auto-completes sessions that have passed end time. */
    void autoCompleteExpiredSessions();
}
