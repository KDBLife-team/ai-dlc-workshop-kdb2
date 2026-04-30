package com.tableorder.menu.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * 메뉴 다국어 번역 엔티티.
 *
 * <p>메뉴명과 설명의 다국어 번역을 저장한다.</p>
 *
 * <p>테이블: {@code menu_translations}</p>
 */
@Entity
@Table(name = "menu_translations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"menu_id", "language_code"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 소속 메뉴 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    /** 언어 코드 (예: "en") */
    @Column(name = "language_code", length = 10, nullable = false)
    private String languageCode;

    /** 번역된 메뉴명 */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /** 번역된 메뉴 설명 */
    @Column(name = "description", length = 500)
    private String description;
}
