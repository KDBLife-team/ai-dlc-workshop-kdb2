package com.tableorder.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 모든 API 응답을 감싸는 공통 응답 래퍼 클래스.
 *
 * <p>성공/실패 여부, 데이터, 메시지, 에러 상세를 일관된 형식으로 반환한다.</p>
 *
 * <p>사용 예시:</p>
 * <pre>
 *   // 성공 응답
 *   ApiResponse.success(data);
 *   ApiResponse.success(data, "처리 완료");
 *
 *   // 에러 응답
 *   ApiResponse.error("ERROR_CODE", "에러 메시지");
 * </pre>
 *
 * @param <T> 응답 데이터의 타입
 */
@Getter
@Builder
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /** 요청 처리 성공 여부 */
    private final boolean success;

    /** 응답 데이터 (성공 시) */
    private final T data;

    /** 응답 메시지 (선택적) */
    private final String message;

    /** 에러 상세 정보 (실패 시) */
    private final ErrorDetail error;

    /**
     * 데이터만 포함하는 성공 응답을 생성한다.
     *
     * @param data 응답 데이터
     * @param <T>  데이터 타입
     * @return 성공 ApiResponse
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .build();
    }

    /**
     * 데이터와 메시지를 포함하는 성공 응답을 생성한다.
     *
     * @param data    응답 데이터
     * @param message 응답 메시지
     * @param <T>     데이터 타입
     * @return 성공 ApiResponse
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .message(message)
                .build();
    }

    /**
     * 에러 코드와 메시지를 포함하는 실패 응답을 생성한다.
     *
     * @param code    에러 코드
     * @param message 에러 메시지
     * @param <T>     데이터 타입
     * @return 실패 ApiResponse
     */
    public static <T> ApiResponse<T> error(String code, String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .error(new ErrorDetail(code, message, null))
                .build();
    }

    /**
     * 에러 코드, 메시지, 상세 정보를 포함하는 실패 응답을 생성한다.
     *
     * @param code    에러 코드
     * @param message 에러 메시지
     * @param details 에러 상세 (예: 필드별 검증 오류)
     * @param <T>     데이터 타입
     * @return 실패 ApiResponse
     */
    public static <T> ApiResponse<T> error(String code, String message, Object details) {
        return ApiResponse.<T>builder()
                .success(false)
                .error(new ErrorDetail(code, message, details))
                .build();
    }

    /**
     * 에러 응답의 상세 정보를 담는 내부 클래스.
     */
    @Getter
    @AllArgsConstructor
    public static class ErrorDetail {
        /** 에러 코드 (예: "INVALID_CREDENTIALS") */
        private final String code;

        /** 사용자에게 표시할 에러 메시지 */
        private final String message;

        /** 추가 에러 상세 (예: 필드별 검증 오류 맵) */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private final Object details;
    }
}
