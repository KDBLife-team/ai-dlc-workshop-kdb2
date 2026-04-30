package com.tableorder.store.dto;

import com.tableorder.store.entity.Store;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 매장 정보 응답 DTO.
 *
 * <p>매장 엔티티에서 API 응답에 필요한 필드만 추출하여 반환한다.
 * 비밀번호 등 민감 정보는 포함하지 않는다.</p>
 */
@Getter
@Builder
@AllArgsConstructor
public class StoreDto {

    /** 매장 ID */
    private Long id;

    /** 매장 고유 코드 */
    private String storeCode;

    /** 매장명 */
    private String name;

    /** 매장 주소 */
    private String address;

    /** 매장 전화번호 */
    private String phone;

    /**
     * Store 엔티티를 StoreDto로 변환한다.
     *
     * @param store 매장 엔티티
     * @return 변환된 StoreDto
     */
    public static StoreDto from(Store store) {
        return StoreDto.builder()
                .id(store.getId())
                .storeCode(store.getStoreCode())
                .name(store.getName())
                .address(store.getAddress())
                .phone(store.getPhone())
                .build();
    }
}
