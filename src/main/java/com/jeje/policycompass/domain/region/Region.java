package com.jeje.policycompass.domain.region;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum Region {

    SEOUL(1, "서울특별시"),
    BUSAN(2, "부산광역시"),
    DAEGU(3, "대구광역시"),
    INCHEON(4, "인천광역시"),
    GWANGJU(5, "광주광역시"),
    DAEJEON(6, "대전광역시"),
    ULSAN(7, "울산광역시"),
    SEJONG(8, "세종특별자치시"),
    GYEONGGI(9, "경기도"),
    GANGWON(10, "강원도");

    private final int id;
    private final String name;

    Region(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * JSON → Enum 변환
     * 요청 시 지역명 또는 id로 Enum 상수를 변환합니다.
     */
    @JsonCreator
    public static Region fromValue(Object value) {
        if (value instanceof Number) {
            int intValue = ((Number) value).intValue();
            return Arrays.stream(values())
                    .filter(region -> region.id == intValue)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 지역 ID입니다: " + value));
        }

        String strValue = value.toString();
        return Arrays.stream(values())
                .filter(region -> region.name.equals(strValue) || region.name().equalsIgnoreCase(strValue))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 지역명입니다: " + value));
    }

    /**
     * Enum → JSON 변환
     * API 응답 시 지역명을 반환합니다.
     */
    @JsonValue
    public String getName() {
        return name;
    }
}
