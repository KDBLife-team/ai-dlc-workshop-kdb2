package com.tableorder.menu.entity;

import com.tableorder.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 메뉴 엔티티.
 *
 * <p>매장에서 판매하는 개별 메뉴 항목을 나타낸다.
 * 카테고리에 소속되며, 가격/이미지/정렬순서를 가진다.
 * 다국어 번역({@link MenuTranslation})을 포함할 수 있다.</p>
 *
 * <p>테이블: {@code menus}</p>
 */
@Entity
@Table(name = "menus")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Menu extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 소속 매장 ID */
    @Column(name = "store_id", nullable = false)
    private Long storeId;

    /** 소속 카테고리 ID */
    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    /** 메뉴명 (기본 언어: 한국어) */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /** 메뉴 설명 (기본 언어: 한국어) */
    @Column(name = "description", length = 500)
    private String description;

    /** 가격 (원) */
    @Column(name = "price", nullable = false)
    private Integer price;

    /** 메뉴 이미지 URL */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /** 노출 정렬 순서 (낮을수록 먼저 표시) */
    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    /** 활성 상태 (false이면 고객에게 미노출) */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /** 다국어 번역 목록 */
    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MenuTranslation> translations = new ArrayList<>();
}
