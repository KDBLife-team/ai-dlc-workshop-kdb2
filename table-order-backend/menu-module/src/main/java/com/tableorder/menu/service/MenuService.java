package com.tableorder.menu.service;

import com.tableorder.common.exception.BusinessException;
import com.tableorder.common.exception.ErrorCode;
import com.tableorder.menu.dto.CategoryDto;
import com.tableorder.menu.dto.MenuCreateRequest;
import com.tableorder.menu.dto.MenuDto;
import com.tableorder.menu.dto.MenuOrderRequest;
import com.tableorder.menu.entity.Category;
import com.tableorder.menu.entity.Menu;
import com.tableorder.menu.entity.MenuTranslation;
import com.tableorder.menu.repository.CategoryRepository;
import com.tableorder.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 메뉴 비즈니스 로직을 처리하는 서비스.
 *
 * <p>메뉴 CRUD, 카테고리 조회, 메뉴 순서 변경, 다국어 지원 기능을 제공한다.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuService {

    private final MenuRepository menuRepository;
    private final CategoryRepository categoryRepository;

    /**
     * 매장의 카테고리 목록을 조회한다.
     */
    public List<CategoryDto> getCategories(Long storeId, String lang) {
        return categoryRepository.findByStoreIdAndIsActiveTrueOrderBySortOrderAsc(storeId)
                .stream()
                .map(c -> CategoryDto.from(c, lang))
                .toList();
    }

    /**
     * 카테고리별 메뉴 목록을 조회한다.
     * categoryId가 null이면 매장 전체 메뉴를 조회한다.
     */
    public List<MenuDto> getMenus(Long storeId, Long categoryId, String lang) {
        List<Menu> menus;
        if (categoryId != null) {
            menus = menuRepository.findByStoreIdAndCategoryIdAndIsActiveTrueOrderBySortOrderAsc(storeId, categoryId);
        } else {
            menus = menuRepository.findByStoreIdAndIsActiveTrueOrderBySortOrderAsc(storeId);
        }
        return menus.stream()
                .map(m -> MenuDto.from(m, lang))
                .toList();
    }

    /**
     * 메뉴 상세 정보를 조회한다.
     */
    public MenuDto getMenuDetail(Long storeId, Long menuId, String lang) {
        Menu menu = menuRepository.findByIdAndStoreIdAndIsActiveTrue(menuId, storeId)
                .orElseThrow(() -> new BusinessException("MENU_NOT_FOUND", "메뉴를 찾을 수 없습니다.", HttpStatus.NOT_FOUND));
        return MenuDto.from(menu, lang);
    }

    /**
     * 새로운 메뉴를 등록한다.
     */
    @Transactional
    public MenuDto createMenu(Long storeId, MenuCreateRequest request) {
        // 카테고리 존재 확인
        categoryRepository.findByIdAndStoreIdAndIsActiveTrue(request.getCategoryId(), storeId)
                .orElseThrow(() -> new BusinessException("CATEGORY_NOT_FOUND", "카테고리를 찾을 수 없습니다.", HttpStatus.NOT_FOUND));

        // 정렬 순서: 해당 카테고리의 마지막 순서 + 1
        int nextOrder = menuRepository.countByStoreIdAndCategoryIdAndIsActiveTrue(storeId, request.getCategoryId()) + 1;

        Menu menu = Menu.builder()
                .storeId(storeId)
                .categoryId(request.getCategoryId())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .imageUrl(request.getImageUrl())
                .sortOrder(nextOrder)
                .isActive(true)
                .build();

        // 다국어 번역 추가
        if (request.getTranslations() != null) {
            request.getTranslations().forEach((langCode, data) -> {
                if (data.getName() != null && !data.getName().isBlank()) {
                    MenuTranslation translation = MenuTranslation.builder()
                            .menu(menu)
                            .languageCode(langCode)
                            .name(data.getName())
                            .description(data.getDescription())
                            .build();
                    menu.getTranslations().add(translation);
                }
            });
        }

        Menu saved = menuRepository.save(menu);
        log.info("Menu created: storeId={}, menuId={}, name={}", storeId, saved.getId(), saved.getName());
        return MenuDto.from(saved, "ko");
    }

    /**
     * 메뉴 정보를 수정한다.
     */
    @Transactional
    public MenuDto updateMenu(Long storeId, Long menuId, MenuCreateRequest request) {
        Menu menu = menuRepository.findByIdAndStoreIdAndIsActiveTrue(menuId, storeId)
                .orElseThrow(() -> new BusinessException("MENU_NOT_FOUND", "메뉴를 찾을 수 없습니다.", HttpStatus.NOT_FOUND));

        // 카테고리 변경 시 존재 확인
        if (!menu.getCategoryId().equals(request.getCategoryId())) {
            categoryRepository.findByIdAndStoreIdAndIsActiveTrue(request.getCategoryId(), storeId)
                    .orElseThrow(() -> new BusinessException("CATEGORY_NOT_FOUND", "카테고리를 찾을 수 없습니다.", HttpStatus.NOT_FOUND));
        }

        menu.setCategoryId(request.getCategoryId());
        menu.setName(request.getName());
        menu.setDescription(request.getDescription());
        menu.setPrice(request.getPrice());
        if (request.getImageUrl() != null) {
            menu.setImageUrl(request.getImageUrl());
        }

        // 번역 업데이트
        if (request.getTranslations() != null) {
            menu.getTranslations().clear();
            request.getTranslations().forEach((langCode, data) -> {
                if (data.getName() != null && !data.getName().isBlank()) {
                    MenuTranslation translation = MenuTranslation.builder()
                            .menu(menu)
                            .languageCode(langCode)
                            .name(data.getName())
                            .description(data.getDescription())
                            .build();
                    menu.getTranslations().add(translation);
                }
            });
        }

        log.info("Menu updated: storeId={}, menuId={}", storeId, menuId);
        return MenuDto.from(menu, "ko");
    }

    /**
     * 메뉴를 삭제(비활성화)한다.
     */
    @Transactional
    public void deleteMenu(Long storeId, Long menuId) {
        Menu menu = menuRepository.findByIdAndStoreIdAndIsActiveTrue(menuId, storeId)
                .orElseThrow(() -> new BusinessException("MENU_NOT_FOUND", "메뉴를 찾을 수 없습니다.", HttpStatus.NOT_FOUND));
        menu.setIsActive(false);
        log.info("Menu deleted: storeId={}, menuId={}", storeId, menuId);
    }

    /**
     * 메뉴 노출 순서를 변경한다.
     */
    @Transactional
    public void updateMenuOrder(Long storeId, List<MenuOrderRequest> requests) {
        for (MenuOrderRequest req : requests) {
            Menu menu = menuRepository.findByIdAndStoreIdAndIsActiveTrue(req.getMenuId(), storeId)
                    .orElseThrow(() -> new BusinessException("MENU_NOT_FOUND", "메뉴를 찾을 수 없습니다.", HttpStatus.NOT_FOUND));
            menu.setSortOrder(req.getSortOrder());
        }
        log.info("Menu order updated: storeId={}, count={}", storeId, requests.size());
    }
}
