package com.tableorder.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 관리자 로그인 요청 DTO.
 *
 * <p>매장 코드, 사용자명, 비밀번호를 포함한다.</p>
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /** 매장 고유 코드 (예: "STORE001") */
    @NotBlank(message = "매장 코드를 입력해 주세요.")
    private String storeCode;

    /** 사용자 로그인 ID */
    @NotBlank(message = "사용자명을 입력해 주세요.")
    private String username;

    /** 사용자 비밀번호 (평문, 서버에서 BCrypt로 검증) */
    @NotBlank(message = "비밀번호를 입력해 주세요.")
    private String password;
}
