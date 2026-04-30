package com.tableorder.table.entity;

import com.tableorder.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "table_credentials")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableCredential extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_id", nullable = false)
    private Long storeId;

    @Column(name = "table_id", unique = true, nullable = false)
    private Long tableId;

    @Column(name = "table_password", length = 255, nullable = false)
    private String tablePassword;

    @Column(name = "is_configured", nullable = false)
    @Builder.Default
    private Boolean isConfigured = false;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    public void recordLogin() {
        this.lastLoginAt = LocalDateTime.now();
        this.isConfigured = true;
    }

    public void resetConfiguration() {
        this.isConfigured = false;
    }
}
