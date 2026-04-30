package com.tableorder.table.service;

import com.tableorder.common.exception.BusinessException;
import com.tableorder.common.exception.ErrorCode;
import com.tableorder.table.dto.*;
import com.tableorder.table.entity.RestaurantTable;
import com.tableorder.table.entity.TableCredential;
import com.tableorder.table.entity.TableSession;
import com.tableorder.table.repository.RestaurantTableRepository;
import com.tableorder.table.repository.TableCredentialRepository;
import com.tableorder.table.repository.TableSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TableService {

    private final RestaurantTableRepository restaurantTableRepository;
    private final TableCredentialRepository tableCredentialRepository;
    private final TableSessionRepository tableSessionRepository;
    private final TableCacheService tableCacheService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public TableDto setupTable(Long storeId, TableSetupRequest request) {
        Optional<RestaurantTable> existing = restaurantTableRepository
                .findByStoreIdAndTableNumberAndIsActiveTrue(storeId, request.getTableNumber());

        RestaurantTable table;
        if (existing.isPresent()) {
            table = existing.get();
            table.setDisplayName(request.getDisplayName());
            table.setStatus(RestaurantTable.TableStatus.AVAILABLE);
        } else {
            table = RestaurantTable.builder()
                    .storeId(storeId)
                    .tableNumber(request.getTableNumber())
                    .displayName(request.getDisplayName())
                    .status(RestaurantTable.TableStatus.AVAILABLE)
                    .isActive(true)
                    .build();
        }
        restaurantTableRepository.save(table);

        TableCredential credential = tableCredentialRepository.findByTableId(table.getId())
                .orElse(TableCredential.builder()
                        .storeId(storeId)
                        .tableId(table.getId())
                        .build());
        credential.setTablePassword(passwordEncoder.encode(request.getTablePassword()));
        credential.setIsConfigured(false);
        tableCredentialRepository.save(credential);

        tableCacheService.evict(storeId);

        log.info("Table setup: storeId={}, tableNumber={}", storeId, request.getTableNumber());
        return TableDto.from(table, credential.getIsConfigured());
    }

    public List<TableDto> getTablesByStore(Long storeId) {
        List<TableDto> cached = tableCacheService.get(storeId);
        if (cached != null) {
            return cached;
        }

        List<RestaurantTable> tables = restaurantTableRepository
                .findByStoreIdAndIsActiveTrueOrderByTableNumber(storeId);

        List<TableDto> result = tables.stream()
                .map(table -> {
                    Boolean isConfigured = tableCredentialRepository.findByTableId(table.getId())
                            .map(TableCredential::getIsConfigured)
                            .orElse(false);
                    return TableDto.from(table, isConfigured);
                })
                .toList();

        tableCacheService.put(storeId, result);
        return result;
    }

    public TableDetailDto getTableDetail(Long storeId, Long tableId) {
        RestaurantTable table = restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(tableId, storeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TABLE_NOT_FOUND));

        Boolean isConfigured = tableCredentialRepository.findByTableId(tableId)
                .map(TableCredential::getIsConfigured)
                .orElse(false);

        SessionDto activeSession = tableSessionRepository
                .findByTableIdAndStatus(tableId, TableSession.SessionStatus.ACTIVE)
                .filter(session -> !session.isExpired())
                .map(SessionDto::from)
                .orElse(null);

        return TableDetailDto.builder()
                .id(table.getId())
                .storeId(table.getStoreId())
                .tableNumber(table.getTableNumber())
                .displayName(table.getDisplayName())
                .displayLabel(table.getDisplayLabel())
                .status(table.getStatus().name())
                .isConfigured(isConfigured)
                .activeSession(activeSession)
                .build();
    }

    @Transactional
    public void resetTable(Long storeId, Long tableId) {
        RestaurantTable table = restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(tableId, storeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TABLE_NOT_FOUND));

        Optional<TableSession> activeSession = tableSessionRepository
                .findByTableIdAndStatus(tableId, TableSession.SessionStatus.ACTIVE);
        if (activeSession.isPresent()) {
            throw new BusinessException(ErrorCode.ACTIVE_SESSION_EXISTS);
        }

        tableCredentialRepository.findByTableId(tableId)
                .ifPresent(TableCredential::resetConfiguration);

        table.setStatus(RestaurantTable.TableStatus.INACTIVE);
        restaurantTableRepository.save(table);
        tableCacheService.evict(storeId);

        log.info("Table reset: storeId={}, tableId={}", storeId, tableId);
    }
}
