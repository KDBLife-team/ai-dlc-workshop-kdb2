package com.tableorder.menu.controller;

import com.tableorder.common.dto.ApiResponse;
import com.tableorder.menu.dto.*;
import com.tableorder.menu.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 메뉴 관련 REST API 컨트롤러.
 *
 * <p>카테고리 조회, 메뉴 CRUD, 메뉴 순서 변경 엔드포인트를 제공한다.</p>
 * <p>메뉴 조회는 모든 인증된 사용자, 등록/수정/삭제는 점주(OWNER)만 가능하다.</p>
 *
 * <p>기본 경로: {@code /api/v1/stores/{storeId}}</p>
 */
@RestController
@RequestMapping("/api/v1/stores/{storeId}")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /**
     * 매장의 카테고리 목록을 조회한다.
     *
     * @param storeId 매장 ID
     * @param lang    언어 코드 (기본: ko)
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getCategories(
            @PathVariable Long storeId,
            @RequestParam(defaultValue = "ko") String lang) {
        List<CategoryDto> categories = menuService.getCategories(storeId, lang);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    /**
     * 카테고리별 메뉴 목록을 조회한다.
     *
     * @param storeId    매장 ID
     * @param categoryId 카테고리 ID (선택, 없으면 전체)
     * @param lang       언어 코드 (기본: ko)
     */
    @GetMapping("/menus")
    public ResponseEntity<ApiResponse<List<MenuDto>>> getMenus(
            @PathVariable Long storeId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "ko") String lang) {
        List<MenuDto> menus = menuService.getMenus(storeId, categoryId, lang);
        return ResponseEntity.ok(ApiResponse.success(menus));
    }

    /**
     * 메뉴 상세 정보를 조회한다.
     */
    @GetMapping("/menus/{menuId}")
    public ResponseEntity<ApiResponse<MenuDto>> getMenuDetail(
            @PathVariable Long storeId,
            @PathVariable Long menuId,
            @RequestParam(defaultValue = "ko") String lang) {
        MenuDto menu = menuService.getMenuDetail(storeId, menuId, lang);
        return ResponseEntity.ok(ApiResponse.success(menu));
    }

    /**
     * 새로운 메뉴를 등록한다. (점주만)
     */
    @PostMapping("/menus")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<MenuDto>> createMenu(
            @PathVariable Long storeId,
            @Valid @RequestBody MenuCreateRequest request) {
        MenuDto menu = menuService.createMenu(storeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(menu));
    }

    /**
     * 메뉴 정보를 수정한다. (점주만)
     */
    @PutMapping("/menus/{menuId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<MenuDto>> updateMenu(
            @PathVariable Long storeId,
            @PathVariable Long menuId,
            @Valid @RequestBody MenuCreateRequest request) {
        MenuDto menu = menuService.updateMenu(storeId, menuId, request);
        return ResponseEntity.ok(ApiResponse.success(menu));
    }

    /**
     * 메뉴를 삭제한다. (점주만)
     */
    @DeleteMapping("/menus/{menuId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> deleteMenu(
            @PathVariable Long storeId,
            @PathVariable Long menuId) {
        menuService.deleteMenu(storeId, menuId);
        return ResponseEntity.ok(ApiResponse.success(null, "메뉴가 삭제되었습니다."));
    }

    /**
     * 메뉴 노출 순서를 변경한다. (점주만)
     */
    @PutMapping("/menus/order")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<Void>> updateMenuOrder(
            @PathVariable Long storeId,
            @Valid @RequestBody List<MenuOrderRequest> requests) {
        menuService.updateMenuOrder(storeId, requests);
        return ResponseEntity.ok(ApiResponse.success(null, "메뉴 순서가 변경되었습니다."));
    }
}
