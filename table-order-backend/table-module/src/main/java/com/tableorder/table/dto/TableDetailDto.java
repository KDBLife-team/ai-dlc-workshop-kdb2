package com.tableorder.table.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class TableDetailDto {

    private Long id;
    private Long storeId;
    private Integer tableNumber;
    private String displayName;
    private String displayLabel;
    private String status;
    private Boolean isConfigured;
    private SessionDto activeSession;
}
