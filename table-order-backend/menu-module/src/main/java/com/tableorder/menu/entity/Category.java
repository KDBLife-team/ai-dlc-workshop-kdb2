package com.tableorder.menu.entity;

import com.tableorder.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 메뉴 카테고리 엔티티.
 *
 * <p>매장별로 메뉴를 분류하는 카테고리를 나타낸다.
 * 각 카테고리는 정렬 순서({@code sortOrder})를 가지며,
 * 다국어 번역({@link CategoryTranslation})을 포함할 수 있다.</p>
 *
 * <p>테이블: {@code categories}</p>
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 소속 매장 ID */
    @Column(name = "store_id", nullable = false)
    private Long storeId;

    /** 카테고리명 (기본 언어: 한국어) */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /** 노출 정렬 순서 (낮을수록 먼저 표시) */
    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    /** 활성 상태 */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /** 다국어 번역 목록 */
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CategoryTranslation> translations = new ArrayList<>();
}
