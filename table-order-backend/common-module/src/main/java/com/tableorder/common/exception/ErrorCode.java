package com.tableorder.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Auth
    STORE_NOT_FOUND("STORE_NOT_FOUND", "매장을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    INVALID_CREDENTIALS("INVALID_CREDENTIALS", "아이디 또는 비밀번호가 올바르지 않습니다.", HttpStatus.UNAUTHORIZED),
    ACCOUNT_LOCKED("ACCOUNT_LOCKED", "계정이 잠겼습니다. 잠시 후 다시 시도해 주세요.", HttpStatus.TOO_MANY_REQUESTS),
    ACCOUNT_DISABLED("ACCOUNT_DISABLED", "비활성화된 계정입니다.", HttpStatus.FORBIDDEN),
    INVALID_TOKEN("INVALID_TOKEN", "유효하지 않은 토큰입니다.", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED("TOKEN_EXPIRED", "만료된 토큰입니다.", HttpStatus.UNAUTHORIZED),

    // Authorization
    FORBIDDEN("FORBIDDEN", "접근 권한이 없습니다.", HttpStatus.FORBIDDEN),
    STORE_ACCESS_DENIED("STORE_ACCESS_DENIED", "해당 매장에 대한 접근 권한이 없습니다.", HttpStatus.FORBIDDEN),

    // User
    DUPLICATE_USERNAME("DUPLICATE_USERNAME", "이미 사용 중인 사용자명입니다.", HttpStatus.CONFLICT),
    USER_NOT_FOUND("USER_NOT_FOUND", "사용자를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    CANNOT_MODIFY_OWNER("CANNOT_MODIFY_OWNER", "점주 계정은 수정할 수 없습니다.", HttpStatus.FORBIDDEN),

    // Table
    DUPLICATE_TABLE_NUMBER("DUPLICATE_TABLE_NUMBER", "이미 존재하는 테이블 번호입니다.", HttpStatus.CONFLICT),
    TABLE_NOT_FOUND("TABLE_NOT_FOUND", "테이블을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    NO_ACTIVE_SESSION("NO_ACTIVE_SESSION", "활성 세션이 없습니다.", HttpStatus.BAD_REQUEST),
    TABLE_AUTH_FAILED("TABLE_AUTH_FAILED", "테이블 인증에 실패했습니다.", HttpStatus.UNAUTHORIZED),
    TABLE_NOT_CONFIGURED("TABLE_NOT_CONFIGURED", "테이블이 설정되지 않았습니다.", HttpStatus.BAD_REQUEST),
    ACTIVE_SESSION_EXISTS("ACTIVE_SESSION_EXISTS", "활성 세션이 존재합니다. 먼저 이용 완료 처리해 주세요.", HttpStatus.CONFLICT),
    INVALID_DATE_RANGE("INVALID_DATE_RANGE", "유효하지 않은 날짜 범위입니다.", HttpStatus.BAD_REQUEST),

    // Validation
    VALIDATION_ERROR("VALIDATION_ERROR", "입력값 검증에 실패했습니다.", HttpStatus.BAD_REQUEST),

    // General
    INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", "서버 내부 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
