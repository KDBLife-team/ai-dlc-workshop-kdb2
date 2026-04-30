package com.tableorder.menu.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 메뉴 등록 요청 DTO.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MenuCreateRequest {

    /** 카테고리 ID */
    @NotNull(message = "카테고리를 선택해 주세요.")
    private Long categoryId;

    /** 메뉴명 (한국어) */
    @NotBlank(message = "메뉴명을 입력해 주세요.")
    @Size(max = 100, message = "메뉴명은 100자 이내로 입력해 주세요.")
    private String name;

    /** 메뉴 설명 (한국어) */
    @Size(max = 500, message = "설명은 500자 이내로 입력해 주세요.")
    private String description;

    /** 가격 (원) */
    @NotNull(message = "가격을 입력해 주세요.")
    @Min(value = 0, message = "가격은 0원 이상이어야 합니다.")
    @Max(value = 10000000, message = "가격은 1,000만원 이하여야 합니다.")
    private Integer price;

    /** 이미지 URL */
    private String imageUrl;

    /** 다국어 번역 (언어코드 → {name, description}) */
    private Map<String, TranslationData> translations;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TranslationData {
        private String name;
        private String description;
    }
}
