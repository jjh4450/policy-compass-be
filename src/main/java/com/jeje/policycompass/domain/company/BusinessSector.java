package com.jeje.policycompass.domain.company;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum BusinessSector {

    AGRICULTURE("A", "농업, 임업 및 어업"),
    MINING("B", "광업"),
    MANUFACTURING("C", "제조업"),
    ELECTRICITY("D", "전기, 가스, 증기 및 공기조절 공급업"),
    WATER("E", "수도, 하수 및 폐기물 처리, 원료재생업"),
    CONSTRUCTION("F", "건설업"),
    WHOLESALE_RETAIL("G", "도매 및 소매업"),
    TRANSPORTATION("H", "운수 및 창고업"),
    ACCOMMODATION_FOOD("I", "숙박 및 음식점업"),
    INFORMATION_COMMUNICATION("J", "정보통신업"),
    FINANCE_INSURANCE("K", "금융 및 보험업"),
    REAL_ESTATE("L", "부동산업"),
    PROFESSIONAL_SCIENCE("M", "전문, 과학 및 기술 서비스업"),
    BUSINESS_SUPPORT("N", "사업시설 관리, 사업 지원 및 임대 서비스업"),
    PUBLIC_ADMINISTRATION("O", "공공행정, 국방 및 사회보장 행정"),
    EDUCATION("P", "교육 서비스업"),
    HEALTH_SOCIAL_WELFARE("Q", "보건업 및 사회복지 서비스업"),
    ARTS_SPORTS_LEISURE("R", "예술, 스포츠 및 여가관련 서비스업"),
    ASSOCIATION_REPAIR("S", "협회 및 단체, 수리 및 기타 개인 서비스업"),
    HOUSEHOLD_ACTIVITY("T", "가구 내 고용활동 및 달리 분류되지 않은 자가소비 생산활동"),
    INTERNATIONAL("U", "국제 및 외국기관");

    private final String code;
    private final String name;

    BusinessSector(String code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * JSON → Enum 변환
     * 요청 시 코드, 영어명, 또는 한글명으로 Enum 상수를 변환합니다.
     */
    @JsonCreator
    public static BusinessSector fromValue(Object value) {
        String strValue = value.toString().toUpperCase();

        return Arrays.stream(values())
                .filter(sector -> sector.code.equals(strValue))
                .findFirst()
                .or(() -> Arrays.stream(values())
                        .filter(sector -> sector.name().equals(strValue))
                        .findFirst())
                .or(() -> Arrays.stream(values())
                        .filter(sector -> sector.name.equals(value.toString()))
                        .findFirst())
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 업종입니다: " + value));
    }

    /**
     * Enum → JSON 변환
     * API 응답 시 업종코드를 반환합니다.
     */
    @JsonValue
    public String getCode() {
        return code;
    }
}
