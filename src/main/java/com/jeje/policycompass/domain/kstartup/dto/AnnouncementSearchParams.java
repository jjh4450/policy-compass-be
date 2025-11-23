package com.jeje.policycompass.domain.kstartup.dto;

import lombok.Builder;

/**
 * 창업지원 공고 검색 파라미터
 */
@Builder
public record AnnouncementSearchParams(

        /** 페이지 번호 (기본값 1) */
        @Builder.Default
        Integer  page,

        /** 페이지당 결과 수 (기본값 10) */
        @Builder.Default
        Integer perPage,

        /** 통합 공고 여부 (Y/N) */
        String intgPbancYn,

        /** 통합 공고 사업 명 */
        String intgPbancBizNm,

        /** 지원 사업 공고 명 */
        String bizPbancNm,

        /** 지원 분야 */
        String suptBizClsfc,

        /** 신청 대상 내용 */
        String aplyTrgtCtnt,

        /** 지역명 */
        String suptRegin,

        /** 공고 접수 시작 일시 이상 (yyyyMMdd) */
        String pbancRcptBgngDt,

        /** 공고 접수 종료 일시 이하 (yyyyMMdd) */
        String pbancRcptEndDt,

        /** 신청 대상 (청소년, 대학생, 일반인) */
        String aplyTrgt,

        /** 창업 기간 (7년미만, 5년미만, 3년미만, 2년미만, 1년미만, 예비창업자) */
        String bizEnyy,

        /** 대상 연령 (만 20세 미만, 만 20세 이상 ~ 만 39세 이하, 만 40세 이상) */
        String bizTrgtAge,

        /** 우대 사항 */
        String prfnMatr,

        /** 모집 진행 여부 (기본Y, 모집중Y, 모집마감N) */
        String rcrtPrgsYn

) {
    public AnnouncementSearchParams {
        // 기본값 처리
        if (page == 0) page = 1;
        if (perPage == 0) perPage = 10;
    }

    /**
     * 기본값이 설정된 빌더를 반환합니다.
     * page=1, perPage=10으로 초기화됩니다.
     */
    public static AnnouncementSearchParamsBuilder builder() {
        return new AnnouncementSearchParamsBuilder()
                .page(1)
                .perPage(10);
    }
}
