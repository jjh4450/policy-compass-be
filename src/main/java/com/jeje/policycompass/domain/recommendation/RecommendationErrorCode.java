package com.jeje.policycompass.domain.recommendation;

import com.jeje.policycompass.global.response.ErrorCode;
import org.springframework.http.HttpStatus;

public enum RecommendationErrorCode implements ErrorCode {

    EMPTY_INFO(5001, "정보 배열 값이 비어있습니다.", HttpStatus.NOT_FOUND)
    ;

    private final Integer code;
    private final String message;
    private final HttpStatus httpStatus;

    RecommendationErrorCode(Integer code, String message, HttpStatus httpStatus) {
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
