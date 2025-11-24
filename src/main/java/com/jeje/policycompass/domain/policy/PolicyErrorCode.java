package com.jeje.policycompass.domain.policy;

import com.jeje.policycompass.global.response.ErrorCode;
import org.springframework.http.HttpStatus;

public enum PolicyErrorCode implements ErrorCode {

    POLICY_NOT_FOUND(4000, "정책 정보를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    POLICY_INVALID_REQUEST(4001, "잘못된 정책 요청입니다.", HttpStatus.BAD_REQUEST);

    private final Integer code;
    private final String message;
    private final HttpStatus httpStatus;

    PolicyErrorCode(Integer code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
