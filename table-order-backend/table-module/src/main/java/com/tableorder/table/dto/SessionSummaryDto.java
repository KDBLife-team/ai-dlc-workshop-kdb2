package com.tableorder.table.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class SessionSummaryDto {

    private String sessionUuid;
    private Long tableId;
    private Integer tableNumber;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private int orderCount;
    private BigDecimal totalAmount;
}
