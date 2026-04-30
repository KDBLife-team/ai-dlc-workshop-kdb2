package com.tableorder.table.dto;

import com.tableorder.table.entity.TableSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class SessionDto {

    private Long id;
    private String sessionUuid;
    private Long tableId;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime lastActivityAt;

    public static SessionDto from(TableSession session) {
        return SessionDto.builder()
                .id(session.getId())
                .sessionUuid(session.getSessionUuid())
                .tableId(session.getTableId())
                .status(session.getStatus().name())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .lastActivityAt(session.getLastActivityAt())
                .build();
    }
}
