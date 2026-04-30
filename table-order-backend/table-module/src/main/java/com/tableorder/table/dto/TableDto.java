package com.tableorder.table.dto;

import com.tableorder.table.entity.RestaurantTable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class TableDto {

    private Long id;
    private Long storeId;
    private Integer tableNumber;
    private String displayName;
    private String displayLabel;
    private String status;
    private Boolean isConfigured;

    public static TableDto from(RestaurantTable table, Boolean isConfigured) {
        return TableDto.builder()
                .id(table.getId())
                .storeId(table.getStoreId())
                .tableNumber(table.getTableNumber())
                .displayName(table.getDisplayName())
                .displayLabel(table.getDisplayLabel())
                .status(table.getStatus().name())
                .isConfigured(isConfigured)
                .build();
    }
}
