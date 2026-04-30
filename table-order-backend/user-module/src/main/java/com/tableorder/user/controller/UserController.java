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

@RestController
@RequestMapping("/api/v1/stores/{storeId}/managers")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<List<UserDto>>> getManagers(@PathVariable Long storeId) {
        List<UserDto> managers = userService.getManagersByStore(storeId);
        return ResponseEntity.ok(ApiResponse.success(managers));
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<UserDto>> createManager(
            @PathVariable Long storeId,
            @Valid @RequestBody CreateManagerRequest request) {
        UserDto manager = userService.createManager(storeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(manager));
    }

    @PutMapping("/{managerId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<UserDto>> updateManager(
            @PathVariable Long storeId,
            @PathVariable Long managerId,
            @Valid @RequestBody CreateManagerRequest request) {
        UserDto manager = userService.updateManager(storeId, managerId, request);
        return ResponseEntity.ok(ApiResponse.success(manager));
    }

    @DeleteMapping("/{managerId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> deleteManager(
            @PathVariable Long storeId,
            @PathVariable Long managerId) {
        userService.deleteManager(storeId, managerId);
        return ResponseEntity.ok(ApiResponse.success(null, "매니저가 삭제되었습니다."));
    }
}
