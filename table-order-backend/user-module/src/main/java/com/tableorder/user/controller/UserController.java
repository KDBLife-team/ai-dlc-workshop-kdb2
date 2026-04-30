package com.tableorder.user.controller;

import com.tableorder.common.dto.ApiResponse;
import com.tableorder.user.dto.CreateManagerRequest;
import com.tableorder.user.dto.UserDto;
import com.tableorder.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 매니저 관리 REST API 컨트롤러.
 *
 * <p>점주(OWNER)만 접근 가능하며, 매장 소속 매니저의 CRUD를 제공한다.</p>
 *
 * <p>기본 경로: {@code /api/v1/stores/{storeId}/managers}</p>
 */
@RestController
@RequestMapping("/api/v1/stores/{storeId}/managers")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 특정 매장의 매니저 목록을 조회한다.
     *
     * @param storeId 매장 ID
     * @return 매니저 목록
     */
    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<List<UserDto>>> getManagers(@PathVariable Long storeId) {
        List<UserDto> managers = userService.getManagersByStore(storeId);
        return ResponseEntity.ok(ApiResponse.success(managers));
    }

    /**
     * 새로운 매니저를 생성한다.
     *
     * @param storeId 매장 ID
     * @param request 매니저 생성 요청 (username, password)
     * @return 생성된 매니저 정보 (201 Created)
     */
    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<UserDto>> createManager(
            @PathVariable Long storeId,
            @Valid @RequestBody CreateManagerRequest request) {
        UserDto manager = userService.createManager(storeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(manager));
    }

    /**
     * 매니저 정보를 수정한다.
     *
     * @param storeId   매장 ID
     * @param managerId 수정할 매니저 ID
     * @param request   수정 요청 (username, password)
     * @return 수정된 매니저 정보
     */
    @PutMapping("/{managerId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<UserDto>> updateManager(
            @PathVariable Long storeId,
            @PathVariable Long managerId,
            @Valid @RequestBody CreateManagerRequest request) {
        UserDto manager = userService.updateManager(storeId, managerId, request);
        return ResponseEntity.ok(ApiResponse.success(manager));
    }

    /**
     * 매니저를 삭제(비활성화)한다.
     *
     * @param storeId   매장 ID
     * @param managerId 삭제할 매니저 ID
     * @return 삭제 완료 메시지
     */
    @DeleteMapping("/{managerId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> deleteManager(
            @PathVariable Long storeId,
            @PathVariable Long managerId) {
        userService.deleteManager(storeId, managerId);
        return ResponseEntity.ok(ApiResponse.success(null, "매니저가 삭제되었습니다."));
    }
}
