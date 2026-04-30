package com.tableorder.store.controller;

import com.tableorder.common.dto.ApiResponse;
import com.tableorder.store.dto.StoreDto;
import com.tableorder.store.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 매장 관련 REST API 컨트롤러.
 *
 * <p>기본 경로: {@code /api/v1/stores}</p>
 */
@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    /**
     * 매장 ID로 매장 상세 정보를 조회한다.
     *
     * @param storeId 조회할 매장 ID
     * @return 매장 정보를 포함한 성공 응답
     */
    @GetMapping("/{storeId}")
    public ResponseEntity<ApiResponse<StoreDto>> getStore(@PathVariable Long storeId) {
        StoreDto store = storeService.getStoreById(storeId);
        return ResponseEntity.ok(ApiResponse.success(store));
    }
}
