package com.tableorder.table.entity;

import com.tableorder.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "restaurant_tables", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"store_id", "table_number"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantTable extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_id", nullable = false)
    private Long storeId;

    @Column(name = "table_number", nullable = false)
    private Integer tableNumber;

    @Column(name = "display_name", length = 50)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TableStatus status = TableStatus.AVAILABLE;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    public enum TableStatus {
        AVAILABLE, OCCUPIED, INACTIVE
    }

    public String getDisplayLabel() {
        return displayName != null ? displayName : "테이블 " + tableNumber;
    }

    public boolean isAvailable() {
        return this.status == TableStatus.AVAILABLE;
    }

    public boolean isOccupied() {
        return this.status == TableStatus.OCCUPIED;
    }
}
