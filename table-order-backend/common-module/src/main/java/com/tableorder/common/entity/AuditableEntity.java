package com.tableorder.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 생성일시/수정일시를 자동으로 관리하는 감사(Auditing) 기반 엔티티.
 *
 * <p>이 클래스를 상속하면 JPA Auditing에 의해
 * {@code created_at}과 {@code updated_at} 컬럼이 자동으로 채워진다.</p>
 *
 * <p>사용하려면 {@code @EnableJpaAuditing}이 활성화되어 있어야 한다.</p>
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {

    /** 엔티티 생성 일시 (최초 저장 시 자동 설정, 이후 변경 불가) */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 엔티티 최종 수정 일시 (저장할 때마다 자동 갱신) */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
