package com.tableorder.user.dto;

import com.tableorder.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 사용자 정보 응답 DTO.
 *
 * <p>비밀번호를 제외한 사용자 기본 정보를 API 응답으로 반환한다.</p>
 */
@Getter
@Builder
@AllArgsConstructor
public class UserDto {

    /** 사용자 ID */
    private Long id;

    /** 소속 매장 ID */
    private Long storeId;

    /** 사용자명 */
    private String username;

    /** 역할 (OWNER 또는 MANAGER) */
    private String role;

    /** 계정 생성 일시 */
    private LocalDateTime createdAt;

    /** 계정 최종 수정 일시 */
    private LocalDateTime updatedAt;

    /**
     * User 엔티티를 UserDto로 변환한다.
     *
     * @param user 사용자 엔티티
     * @return 변환된 UserDto
     */
    public static UserDto from(User user) {
        return UserDto.builder()
                .id(user.getId())
                .storeId(user.getStoreId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
