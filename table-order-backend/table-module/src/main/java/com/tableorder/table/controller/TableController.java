package com.tableorder.table.controller;

import com.tableorder.common.dto.ApiResponse;
import com.tableorder.common.dto.PageResponse;
import com.tableorder.table.dto.*;
import com.tableorder.table.service.TableService;
import com.tableorder.table.service.TableSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stores/{storeId}")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;
    private final TableSessionService tableSessionService;

    @PostMapping("/tables")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<TableDto>> setupTable(
            @PathVariable Long storeId,
            @Valid @RequestBody TableSetupRequest request) {
        TableDto table = tableService.setupTable(storeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(table));
    }

    @GetMapping("/tables")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<TableDto>>> getTablesByStore(
            @PathVariable Long storeId) {
        List<TableDto> tables = tableService.getTablesByStore(storeId);
        return ResponseEntity.ok(ApiResponse.success(tables));
    }

    @GetMapping("/tables/{tableId}")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<ApiResponse<TableDetailDto>> getTableDetail(
            @PathVariable Long storeId,
            @PathVariable Long tableId) {
        TableDetailDto detail = tableService.getTableDetail(storeId, tableId);
        return ResponseEntity.ok(ApiResponse.success(detail));
    }

    @PostMapping("/tables/{tableId}/complete")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<ApiResponse<SessionSummaryDto>> completeTableSession(
            @PathVariable Long storeId,
            @PathVariable Long tableId) {
        SessionSummaryDto summary = tableSessionService.completeSession(storeId, tableId);
        return ResponseEntity.ok(ApiResponse.success(summary, "이용 완료 처리되었습니다."));
    }

    @PostMapping("/tables/{tableId}/reset")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> resetTable(
            @PathVariable Long storeId,
            @PathVariable Long tableId) {
        tableService.resetTable(storeId, tableId);
        return ResponseEntity.ok(ApiResponse.success(null, "테이블이 리셋되었습니다. 태블릿 재설정이 필요합니다."));
    }

    @GetMapping("/order-history")
    @PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<SessionHistoryDto>>> getOrderHistory(
            @PathVariable Long storeId,
            @Valid OrderHistoryFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long tableId = null;
        if (filter.getTableNumber() != null) {
            tableId = tableService.getTablesByStore(storeId).stream()
                    .filter(t -> t.getTableNumber().equals(filter.getTableNumber()))
                    .findFirst()
                    .map(TableDto::getId)
                    .orElse(null);
        }

        Page<SessionHistoryDto> history = tableSessionService.getSessionHistory(
                storeId, tableId, filter.getFrom(), filter.getTo(), PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(history)));
    }
}
