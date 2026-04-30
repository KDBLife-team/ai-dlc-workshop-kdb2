package com.tableorder.store.entity;

import com.tableorder.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * 매장 정보 엔티티.
 *
 * <p>테이블 오더 서비스에 등록된 매장을 나타낸다.
 * 각 매장은 고유한 매장 코드({@code storeCode})를 가지며,
 * 하위에 여러 사용자(OWNER/MANAGER)를 가질 수 있다.</p>
 *
 * <p>테이블: {@code stores}</p>
 */
@Entity
@Table(name = "stores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Store extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 매장 고유 코드 (예: "STORE001"), 비즈니스 식별자 */
    @Column(name = "store_code", length = 50, unique = true, nullable = false)
    private String storeCode;

    /** 매장명 */
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    /** 매장 주소 */
    @Column(name = "address", length = 255)
    private String address;

    /** 매장 전화번호 */
    @Column(name = "phone", length = 20)
    private String phone;

    /** 매장 활성 상태 (false이면 비활성화된 매장) */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
