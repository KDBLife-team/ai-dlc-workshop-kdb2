package com.tableorder.menu.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * 카테고리 다국어 번역 엔티티.
 *
 * <p>카테고리명의 다국어 번역을 저장한다.</p>
 *
 * <p>테이블: {@code category_translations}</p>
 */
@Entity
@Table(name = "category_translations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"category_id", "language_code"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 소속 카테고리 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** 언어 코드 (예: "en", "ko") */
    @Column(name = "language_code", length = 10, nullable = false)
    private String languageCode;

    /** 번역된 카테고리명 */
    @Column(name = "name", length = 100, nullable = false)
    private String name;
}
