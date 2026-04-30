package com.tableorder.user.entity;

import com.tableorder.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * 사용자(매장 관리자) 엔티티.
 *
 * <p>매장에 소속된 관리자 계정을 나타낸다.
 * 역할은 점주(OWNER)와 매니저(MANAGER) 두 가지가 있다.</p>
 *
 * <p>동일 매장 내에서 사용자명은 고유해야 한다 (store_id + username 복합 유니크).</p>
 *
 * <p>테이블: {@code users}</p>
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"store_id", "username"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 소속 매장 ID (stores.id 참조) */
    @Column(name = "store_id", nullable = false)
    private Long storeId;

    /** 로그인 사용자명 (매장 내 고유) */
    @Column(name = "username", length = 50, nullable = false)
    private String username;

    /** BCrypt로 해싱된 비밀번호 */
    @Column(name = "password", length = 255, nullable = false)
    private String password;

    /** 사용자 역할 (OWNER: 점주, MANAGER: 매니저) */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role;

    /** 계정 활성 상태 (false이면 논리 삭제된 계정) */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 사용자 역할 열거형.
     */
    public enum UserRole {
        /** 점주 - 매장의 최고 관리자 */
        OWNER,
        /** 매니저 - 점주가 생성한 하위 관리자 */
        MANAGER
    }

    /** 점주 역할인지 확인한다. */
    public boolean isOwner() {
        return this.role == UserRole.OWNER;
    }

    /** 매니저 역할인지 확인한다. */
    public boolean isManager() {
        return this.role == UserRole.MANAGER;
    }
}
