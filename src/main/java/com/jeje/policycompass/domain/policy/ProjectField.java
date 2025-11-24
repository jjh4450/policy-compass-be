package com.jeje.policycompass.domain.policy;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum ProjectField {

    // Enum 상수 이름(RND, COMM 등)이 곧 DB에 저장될 Code 값이 됩니다.
    RND("기술개발(R&D)",    "연구개발, 기술혁신지원"),
    COMM("사업화",           "제품화, 판로개척, 마케팅 지원"),
    START("창업·투자",        "창업패키지, 액셀러레이팅, 투자 연계"),
    EMP("고용·인력",        "고용지원, 직무훈련, 인력 매칭"),
    FAC("시설·공간",        "보육센터 입주, 연구 장비 및 인프라 지원"),
    FIN("금융·융자",        "정책자금, 융자, 보증 지원"),
    EXP("수출·글로벌",      "해외 진출, 수출 판로개척 지원"),
    ESG("ESG·지역균형",     "사회적경제, 지역특화사업, 지속가능경영 지원"),
    GOV("공공조달·행정",    "혁신 시제품 지정, 공공 조달 연계, 행정 지원"),
    ETC("기타",             "위에 해당하지 않는 범용 정책 또는 통합형 사업");

    private final String displayName;
    private final String description;

    ProjectField(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * JSON 역직렬화
     * 입력값으로 "RND" (코드) 혹은 "기술개발(R&D)" (한글명) 모두 처리
     */
    @JsonCreator
    public static ProjectField from(String value) {
        return Arrays.stream(values())
                .filter(f -> f.name().equalsIgnoreCase(value) || f.displayName.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 분야: " + value));
    }

    /**
     * JSON 직렬화
     * 응답 시 "기술개발(R&D)" 출력
     */
    @JsonValue
    public String toValue() {
        return this.displayName;
    }

    /**
     * 전체 ProjectField를 토큰 효율이 가장 좋은 compact key-value 포맷으로 변환합니다.
     * 예: "RND=기술개발(R&D);COMM=사업화;START=창업·투자;..."
     */
    public static String compactDisplayMap() {
        return Arrays.stream(values())
                .map(f -> f.name() + "=" + f.getDisplayName())
                .reduce((a, b) -> a + ";" + b)
                .orElse("");
    }
}