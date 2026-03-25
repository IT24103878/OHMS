package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Queue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QueueRepository extends JpaRepository<Queue, UUID> {

    Optional<Queue> findBySessionSessionId(UUID sessionId);

    @Modifying
    @Transactional
    @Query("UPDATE Queue q SET q.currentNumber = :number, q.lastCalledAt = :calledAt, q.lastUpdated = :now WHERE q.session.sessionId = :sessionId")
    int advanceQueue(@Param("sessionId")  UUID sessionId,
                     @Param("number")     short number,
                     @Param("calledAt")   OffsetDateTime calledAt,
                     @Param("now")        OffsetDateTime now);
}
