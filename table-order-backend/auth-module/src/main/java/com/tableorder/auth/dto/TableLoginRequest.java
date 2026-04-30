package com.tableorder.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TableLoginRequest {

    @NotBlank(message = "매장 코드를 입력해 주세요.")
    private String storeCode;

    @NotNull(message = "테이블 번호를 입력해 주세요.")
    private Integer tableNumber;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    private String tablePassword;
}
