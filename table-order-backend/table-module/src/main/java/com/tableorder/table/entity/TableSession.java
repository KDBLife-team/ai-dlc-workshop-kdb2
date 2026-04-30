package com.tableorder.table.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "table_sessions", indexes = {
        @Index(name = "idx_table_status", columnList = "table_id, status"),
        @Index(name = "idx_store_status", columnList = "store_id, status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableSession {

    private static final long SESSION_DURATION_HOURS = 16;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_uuid", length = 36, unique = true, nullable = false)
    private String sessionUuid;

    @Column(name = "table_id", nullable = false)
    private Long tableId;

    @Column(name = "store_id", nullable = false)
    private Long storeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private SessionStatus status = SessionStatus.ACTIVE;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "last_activity_at", nullable = false)
    private LocalDateTime lastActivityAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum SessionStatus {
        ACTIVE, COMPLETED, EXPIRED
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public boolean isExpired() {
        return this.status == SessionStatus.ACTIVE
                && this.lastActivityAt.plusHours(SESSION_DURATION_HOURS).isBefore(LocalDateTime.now());
    }

    public boolean isActive() {
        return this.status == SessionStatus.ACTIVE && !isExpired();
    }

    public void complete() {
        this.status = SessionStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void expire() {
        this.status = SessionStatus.EXPIRED;
        this.completedAt = LocalDateTime.now();
    }

    public void updateActivity() {
        this.lastActivityAt = LocalDateTime.now();
    }
}
