package com.tableorder.i18n.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * 다국어 지원을 위한 언어 엔티티.
 *
 * <p>시스템에서 지원하는 언어 목록을 관리한다.
 * 하나의 언어만 기본 언어({@code isDefault = true})로 설정할 수 있다.</p>
 *
 * <p>테이블: {@code languages}</p>
 */
@Entity
@Table(name = "languages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 언어 코드 (예: "ko", "en") - ISO 639-1 형식 */
    @Column(name = "code", length = 10, unique = true, nullable = false)
    private String code;

    /** 언어 표시명 (예: "한국어", "English") */
    @Column(name = "name", length = 50, nullable = false)
    private String name;

    /** 기본 언어 여부 (시스템 전체에서 하나만 true) */
    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    /** 언어 활성 상태 (false이면 비활성화) */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
