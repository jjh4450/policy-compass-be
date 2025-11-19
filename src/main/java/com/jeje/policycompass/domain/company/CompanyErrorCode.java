package com.jeje.policycompass.domain.company;

import com.jeje.policycompass.global.response.ErrorCode;
import org.springframework.http.HttpStatus;

public enum CompanyErrorCode implements ErrorCode {
    COMPANY_NOT_FOUND(5001, "해당 회사를 찾을 수 없습니다", HttpStatus.NOT_FOUND)
    ;

    private final Integer code;
    private final String message;
    private final HttpStatus httpStatus;

    CompanyErrorCode(Integer code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getMessage() {
        return this.message;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return this.httpStatus;
    }
}