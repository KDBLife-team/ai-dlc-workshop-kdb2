package com.tableorder.menu.dto;

import com.tableorder.menu.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 카테고리 응답 DTO.
 */
@Getter
@Builder
@AllArgsConstructor
public class CategoryDto {

    private Long id;
    private String name;
    private Integer sortOrder;

    /**
     * Category 엔티티를 DTO로 변환한다.
     * 언어 코드가 지정되면 해당 번역을 사용하고, 없으면 기본 이름을 사용한다.
     */
    public static CategoryDto from(Category category, String lang) {
        String displayName = category.getName();
        if (lang != null && !lang.equals("ko")) {
            displayName = category.getTranslations().stream()
                    .filter(t -> t.getLanguageCode().equals(lang))
                    .findFirst()
                    .map(t -> t.getName())
                    .orElse(category.getName());
        }
        return CategoryDto.builder()
                .id(category.getId())
                .name(displayName)
                .sortOrder(category.getSortOrder())
                .build();
    }
}
