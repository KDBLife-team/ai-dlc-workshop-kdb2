package com.tableorder.store.dto;

import com.tableorder.store.entity.Store;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class StoreDto {

    private Long id;
    private String storeCode;
    private String name;
    private String address;
    private String phone;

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
