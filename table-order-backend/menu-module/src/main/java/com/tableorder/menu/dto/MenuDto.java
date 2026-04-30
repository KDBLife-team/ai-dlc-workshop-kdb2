package com.tableorder.menu.dto;

import com.tableorder.menu.entity.Menu;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 메뉴 응답 DTO.
 */
@Getter
@Builder
@AllArgsConstructor
public class MenuDto {

    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private Integer price;
    private String imageUrl;
    private Integer sortOrder;

    /**
     * Menu 엔티티를 DTO로 변환한다.
     * 언어 코드가 지정되면 해당 번역을 사용하고, 없으면 기본 이름/설명을 사용한다.
     */
    public static MenuDto from(Menu menu, String lang) {
        String displayName = menu.getName();
        String displayDesc = menu.getDescription();

        if (lang != null && !lang.equals("ko")) {
            menu.getTranslations().stream()
                    .filter(t -> t.getLanguageCode().equals(lang))
                    .findFirst()
                    .ifPresent(t -> {
                        // 람다 내에서 직접 할당 불가하므로 builder에서 처리
                    });

            var translation = menu.getTranslations().stream()
                    .filter(t -> t.getLanguageCode().equals(lang))
                    .findFirst();
            if (translation.isPresent()) {
                displayName = translation.get().getName();
                displayDesc = translation.get().getDescription() != null
                        ? translation.get().getDescription() : menu.getDescription();
            }
        }

        return MenuDto.builder()
                .id(menu.getId())
                .categoryId(menu.getCategoryId())
                .name(displayName)
                .description(displayDesc)
                .price(menu.getPrice())
                .imageUrl(menu.getImageUrl())
                .sortOrder(menu.getSortOrder())
                .build();
    }
}
