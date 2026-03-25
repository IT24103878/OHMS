package com.ITP_IT_35.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "queue")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Queue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "queue_id", nullable = false, updatable = false)
    private UUID queueId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false, unique = true)
    private Session session;

    @Column(name = "current_number", nullable = false)
    @Builder.Default
    private short currentNumber = 0;

    @Column(name = "waiting_current_number", nullable = false)
    @Builder.Default
    private short waitingCurrentNumber = 0;

    @Column(name = "is_in_waiting_queue", nullable = false)
    @Builder.Default
    private boolean isInWaitingQueue = false;

    @Column(name = "last_called_at")
    private OffsetDateTime lastCalledAt;

    @Column(name = "last_updated", nullable = false)
    @Builder.Default
    private OffsetDateTime lastUpdated = OffsetDateTime.now();
}
