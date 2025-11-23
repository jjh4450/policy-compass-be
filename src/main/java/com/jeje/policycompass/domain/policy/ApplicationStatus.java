package com.jeje.policycompass.domain.policy;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import dev.langchain4j.agent.tool.Tool;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum ApplicationStatus {
    SCHEDULED("모집예정"),
    RECRUITING("모집중"),
    CLOSED("마감"),
    ENDED("종료");

    private final String description;

    ApplicationStatus(String description) {
        this.description = description;
    }

    /**
     * JSON 역직렬화 (JSON -> Object)
     * 입력값으로 "모집예정" 같은 한글 설명이나 "SCHEDULED" 같은 영문 상수명 모두 처리 가능
     */
    @JsonCreator
    public static ApplicationStatus fromDisplayName(String name) {
        return Arrays.stream(values())
                .filter(s -> s.description.equals(name) || s.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("잘못된 모집 상태: " + name));
    }

    /**
     * JSON 직렬화 (Object -> JSON)
     * API 응답 시 "SCHEDULED" 대신 "모집예정"으로 출력됨
     */
    @JsonValue
    public String toValue() {
        return this.description;
    }
}