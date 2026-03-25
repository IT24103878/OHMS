package com.ITP_IT_35.backend.entity;

import com.ITP_IT_35.backend.entity.enums.ChatbotIntent;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "chatbot_messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatbotMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "message_id", nullable = false, updatable = false)
    private UUID messageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chatbot_session_id", nullable = false)
    private ChatbotSession chatbotSession;

    @Column(name = "sender", nullable = false, length = 10)
    private String sender;   // "USER" or "BOT"

    @Enumerated(EnumType.STRING)
    @Column(name = "intent", length = 30)
    @Builder.Default
    private ChatbotIntent intent = ChatbotIntent.UNKNOWN;

    @Column(name = "message_text", nullable = false)
    private String messageText;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}
