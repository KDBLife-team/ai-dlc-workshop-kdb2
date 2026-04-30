package com.tableorder.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 토큰 갱신 요청 DTO.
 *
 * <p>기존에 발급받은 Refresh Token을 전달하여 새로운 토큰 쌍을 요청한다.</p>
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshRequest {

    /** 이전에 발급받은 Refresh Token 문자열 */
    @NotBlank(message = "리프레시 토큰을 입력해 주세요.")
    private String refreshToken;
}
