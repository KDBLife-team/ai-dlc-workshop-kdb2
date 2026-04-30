package com.tableorder.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 비즈니스 로직에서 발생하는 예외를 나타내는 커스텀 런타임 예외.
 *
 * <p>에러 코드와 HTTP 상태 코드를 함께 전달하여
 * {@link GlobalExceptionHandler}에서 일관된 에러 응답을 생성할 수 있도록 한다.</p>
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 에러 코드 (예: "INVALID_CREDENTIALS", "STORE_NOT_FOUND") */
    private final String errorCode;

    /** 클라이언트에 반환할 HTTP 상태 코드 */
    private final HttpStatus httpStatus;

    /**
     * 에러 코드, 메시지, HTTP 상태를 직접 지정하여 예외를 생성한다.
     *
     * @param errorCode  에러 코드 문자열
     * @param message    에러 메시지
     * @param httpStatus HTTP 상태 코드
     */
    public BusinessException(String errorCode, String message, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    /**
     * {@link ErrorCode} 열거형을 사용하여 예외를 생성한다.
     *
     * @param errorCode 미리 정의된 에러 코드
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode.getCode();
        this.httpStatus = errorCode.getHttpStatus();
    }
}
