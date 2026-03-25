package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.response.DualQueueResponse;
import java.util.UUID;

public interface QueueService {
    DualQueueResponse getQueue(UUID sessionId);
    /** Advance the main (confirmed) queue by 1. Switches to waiting queue if main is exhausted. */
    DualQueueResponse advanceMainQueue(UUID sessionId);
    /** Advance the waiting (unconfirmed) queue by 1. */
    DualQueueResponse advanceWaitingQueue(UUID sessionId);
}
