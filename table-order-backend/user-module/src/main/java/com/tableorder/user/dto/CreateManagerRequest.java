package com.tableorder.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreateManagerRequest {

    @NotBlank(message = "사용자명을 입력해 주세요.")
    @Size(min = 4, max = 50, message = "사용자명은 4~50자로 입력해 주세요.")
    @Pattern(regexp = "^[a-z0-9]+$", message = "사용자명은 영문 소문자와 숫자만 사용할 수 있습니다.")
    private String username;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    @Size(min = 8, max = 128, message = "비밀번호는 8~128자로 입력해 주세요.")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{}|;:',.<>?/~]).+$",
            message = "비밀번호는 영문, 숫자, 특수문자를 모두 포함해야 합니다.")
    private String password;
}
