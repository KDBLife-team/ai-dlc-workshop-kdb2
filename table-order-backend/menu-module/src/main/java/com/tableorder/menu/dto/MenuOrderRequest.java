package com.tableorder.menu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 메뉴 순서 변경 요청 DTO.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MenuOrderRequest {

    /** 메뉴 ID */
    @NotNull
    private Long menuId;

    /** 새로운 정렬 순서 */
    @NotNull
    private Integer sortOrder;
}
