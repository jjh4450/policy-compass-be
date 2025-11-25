package com.jeje.policycompass.domain.company;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum CompanySize {
    SME("중소기업"),
    MME("중견기업"),
    MAJ("대기업");

    private final String description;

    CompanySize(String description) {
        this.description = description;
    }

    /**
     * JSON -> Enum 변환: API 요청 시 "소기업" 이라는 문자열을 Enum 상수로 변환합니다.
     */
    @JsonCreator
    public static CompanySize fromDescription(String value) {
        return Arrays.stream(values())
                .filter(size -> size.description.equals(value) || size.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 기업 규모입니다: " + value));
    }

    /**
     * Enum -> JSON 변환: API 응답 시 Enum 상수를 "소기업" 이라는 문자열로 변환합니다.
     */
    @JsonValue
    public String getDescription() {
        return description;
    }

}