package com.tableorder.table.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TableSetupRequest {

    @NotNull(message = "테이블 번호를 입력해 주세요.")
    @Min(value = 1, message = "테이블 번호는 1 이상이어야 합니다.")
    @Max(value = 50, message = "테이블 번호는 50 이하여야 합니다.")
    private Integer tableNumber;

    @Size(max = 50, message = "표시 이름은 50자 이하로 입력해 주세요.")
    private String displayName;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    @Size(min = 4, message = "비밀번호는 4자 이상이어야 합니다.")
    private String tablePassword;
}
