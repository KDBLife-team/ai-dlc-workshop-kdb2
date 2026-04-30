package com.tableorder.table.dto;

import com.tableorder.table.entity.TableSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class SessionHistoryDto {

    private Long sessionId;
    private String sessionUuid;
    private Long tableId;
    private Integer tableNumber;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private int orderCount;
    private BigDecimal totalAmount;

    public static SessionHistoryDto from(TableSession session, Integer tableNumber,
                                          int orderCount, BigDecimal totalAmount) {
        return SessionHistoryDto.builder()
                .sessionId(session.getId())
                .sessionUuid(session.getSessionUuid())
                .tableId(session.getTableId())
                .tableNumber(tableNumber)
                .status(session.getStatus().name())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .orderCount(orderCount)
                .totalAmount(totalAmount)
                .build();
    }
}
