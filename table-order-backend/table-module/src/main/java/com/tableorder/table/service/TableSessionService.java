package com.tableorder.table.service;

import com.tableorder.common.exception.BusinessException;
import com.tableorder.common.exception.ErrorCode;
import com.tableorder.table.dto.SessionDto;
import com.tableorder.table.dto.SessionHistoryDto;
import com.tableorder.table.dto.SessionSummaryDto;
import com.tableorder.table.entity.RestaurantTable;
import com.tableorder.table.entity.TableSession;
import com.tableorder.table.repository.RestaurantTableRepository;
import com.tableorder.table.repository.TableSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TableSessionService {

    private final TableSessionRepository tableSessionRepository;
    private final RestaurantTableRepository restaurantTableRepository;
    private final TableCacheService tableCacheService;

    @Transactional
    public SessionDto getOrCreateSession(Long tableId, Long storeId) {
        Optional<TableSession> existing = tableSessionRepository.findByTableIdAndStatus(
                tableId, TableSession.SessionStatus.ACTIVE);

        if (existing.isPresent()) {
            TableSession session = existing.get();
            if (session.isExpired()) {
                session.expire();
                tableSessionRepository.save(session);
                log.info("Session expired: sessionUuid={}, tableId={}", session.getSessionUuid(), tableId);
            } else {
                session.updateActivity();
                tableSessionRepository.save(session);
                return SessionDto.from(session);
            }
        }

        LocalDateTime now = LocalDateTime.now();
        TableSession newSession = TableSession.builder()
                .sessionUuid(UUID.randomUUID().toString())
                .tableId(tableId)
                .storeId(storeId)
                .status(TableSession.SessionStatus.ACTIVE)
                .startedAt(now)
                .lastActivityAt(now)
                .build();
        tableSessionRepository.save(newSession);

        RestaurantTable table = restaurantTableRepository.findById(tableId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TABLE_NOT_FOUND));
        table.setStatus(RestaurantTable.TableStatus.OCCUPIED);
        restaurantTableRepository.save(table);
        tableCacheService.evict(storeId);

        log.info("New session created: sessionUuid={}, tableId={}", newSession.getSessionUuid(), tableId);
        return SessionDto.from(newSession);
    }

    @Transactional(readOnly = true)
    public Optional<SessionDto> getActiveSession(Long tableId) {
        return tableSessionRepository.findByTableIdAndStatus(tableId, TableSession.SessionStatus.ACTIVE)
                .map(session -> {
                    if (session.isExpired()) {
                        return null;
                    }
                    return SessionDto.from(session);
                });
    }

    @Transactional
    public SessionSummaryDto completeSession(Long storeId, Long tableId) {
        RestaurantTable table = restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(tableId, storeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TABLE_NOT_FOUND));

        TableSession session = tableSessionRepository.findByTableIdAndStatus(tableId, TableSession.SessionStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.NO_ACTIVE_SESSION));

        if (session.isExpired()) {
            session.expire();
        } else {
            session.complete();
        }
        tableSessionRepository.save(session);

        table.setStatus(RestaurantTable.TableStatus.AVAILABLE);
        restaurantTableRepository.save(table);
        tableCacheService.evict(storeId);

        log.info("Session completed: sessionUuid={}, tableId={}", session.getSessionUuid(), tableId);

        // Mock: 통합 시 OrderService에서 실제 주문 수/금액 조회
        return SessionSummaryDto.builder()
                .sessionUuid(session.getSessionUuid())
                .tableId(tableId)
                .tableNumber(table.getTableNumber())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .orderCount(0)
                .totalAmount(BigDecimal.ZERO)
                .build();
    }

    @Transactional
    public void updateActivity(String sessionUuid) {
        tableSessionRepository.findBySessionUuid(sessionUuid)
                .ifPresent(session -> {
                    if (session.isActive()) {
                        session.updateActivity();
                        tableSessionRepository.save(session);
                    }
                });
    }

    @Transactional(readOnly = true)
    public Page<SessionHistoryDto> getSessionHistory(Long storeId, Long tableId,
                                                      LocalDate from, LocalDate to,
                                                      Pageable pageable) {
        if (from.isAfter(to)) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }

        LocalDateTime fromDateTime = from.atStartOfDay();
        LocalDateTime toDateTime = to.atTime(LocalTime.MAX);

        Page<TableSession> sessions;
        if (tableId != null) {
            sessions = tableSessionRepository.findCompletedSessionsByStoreAndTableAndDateRange(
                    storeId, tableId, fromDateTime, toDateTime, pageable);
        } else {
            sessions = tableSessionRepository.findCompletedSessionsByStoreAndDateRange(
                    storeId, fromDateTime, toDateTime, pageable);
        }

        return sessions.map(session -> {
            Integer tableNumber = restaurantTableRepository.findById(session.getTableId())
                    .map(RestaurantTable::getTableNumber)
                    .orElse(null);
            // Mock: 통합 시 OrderService에서 실제 주문 수/금액 조회
            return SessionHistoryDto.from(session, tableNumber, 0, BigDecimal.ZERO);
        });
    }
}
