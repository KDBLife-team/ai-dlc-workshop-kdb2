package com.tableorder.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 애플리케이션 전역에서 사용하는 에러 코드 열거형.
 *
 * <p>각 에러 코드는 고유 코드 문자열, 사용자 메시지, HTTP 상태 코드를 포함한다.
 * {@link BusinessException}과 함께 사용하여 일관된 에러 응답을 제공한다.</p>
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ── 인증(Auth) 관련 ──
    /** 매장 코드로 매장을 찾을 수 없음 */
    STORE_NOT_FOUND("STORE_NOT_FOUND", "매장을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),

    /** 아이디 또는 비밀번호 불일치 */
    INVALID_CREDENTIALS("INVALID_CREDENTIALS", "아이디 또는 비밀번호가 올바르지 않습니다.", HttpStatus.UNAUTHORIZED),

    /** 로그인 시도 초과로 계정 잠금 */
    ACCOUNT_LOCKED("ACCOUNT_LOCKED", "계정이 잠겼습니다. 잠시 후 다시 시도해 주세요.", HttpStatus.TOO_MANY_REQUESTS),

    /** 비활성화된 계정으로 접근 시도 */
    ACCOUNT_DISABLED("ACCOUNT_DISABLED", "비활성화된 계정입니다.", HttpStatus.FORBIDDEN),

    /** 유효하지 않은 JWT 토큰 */
    INVALID_TOKEN("INVALID_TOKEN", "유효하지 않은 토큰입니다.", HttpStatus.UNAUTHORIZED),

    /** 만료된 JWT 토큰 */
    TOKEN_EXPIRED("TOKEN_EXPIRED", "만료된 토큰입니다.", HttpStatus.UNAUTHORIZED),

    // ── 인가(Authorization) 관련 ──
    /** 일반 접근 권한 부족 */
    FORBIDDEN("FORBIDDEN", "접근 권한이 없습니다.", HttpStatus.FORBIDDEN),

    /** 다른 매장 리소스에 대한 접근 시도 */
    STORE_ACCESS_DENIED("STORE_ACCESS_DENIED", "해당 매장에 대한 접근 권한이 없습니다.", HttpStatus.FORBIDDEN),

    // ── 사용자(User) 관련 ──
    /** 동일 매장 내 중복 사용자명 */
    DUPLICATE_USERNAME("DUPLICATE_USERNAME", "이미 사용 중인 사용자명입니다.", HttpStatus.CONFLICT),

    /** 사용자 ID로 사용자를 찾을 수 없음 */
    USER_NOT_FOUND("USER_NOT_FOUND", "사용자를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),

    /** 점주(OWNER) 계정 수정/삭제 시도 */
    CANNOT_MODIFY_OWNER("CANNOT_MODIFY_OWNER", "점주 계정은 수정할 수 없습니다.", HttpStatus.FORBIDDEN),

    // ── 검증(Validation) 관련 ──
    /** 요청 파라미터 검증 실패 */
    VALIDATION_ERROR("VALIDATION_ERROR", "입력값 검증에 실패했습니다.", HttpStatus.BAD_REQUEST),

    // ── 일반(General) ──
    /** 예상치 못한 서버 내부 오류 */
    INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", "서버 내부 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR);

    /** 에러 코드 문자열 (API 응답에 포함) */
    private final String code;

    /** 사용자에게 표시할 에러 메시지 */
    private final String message;

    /** 클라이언트에 반환할 HTTP 상태 코드 */
    private final HttpStatus httpStatus;
}
