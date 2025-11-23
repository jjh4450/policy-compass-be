package com.jeje.policycompass.domain.kstartup;

import com.jeje.policycompass.domain.kstartup.dto.AnnouncementResponse;
import com.jeje.policycompass.domain.kstartup.dto.AnnouncementSearchParams;
import com.jeje.policycompass.global.config.PubDataProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;

@Service
@RequiredArgsConstructor
public class KstartupService {

    @Qualifier("kstartupWebClient")
    private final WebClient kstartupWebClient;

    private final PubDataProperties pubDataProperties;

    /**
     * 창업지원 공고 목록 조회 (기본)
     *
     * @param page 페이지 번호
     * @param perPage 페이지당 데이터 수
     * @return 공고 정보 응답
     */
    public Mono<AnnouncementResponse> getAnnouncements(int page, int perPage) {
        return getAnnouncements(AnnouncementSearchParams.builder()
                .page(page)
                .perPage(perPage)
                .build());
    }

    /**
     * 창업지원 공고 목록 조회 (전체 파라미터 지원)
     *
     * @param params 검색 파라미터
     * @return 공고 정보 응답
     */
    public Mono<AnnouncementResponse> getAnnouncements(AnnouncementSearchParams params) {
        return kstartupWebClient.get()
                .uri(uriBuilder -> buildUri(uriBuilder, params))
                .retrieve()
                .bodyToMono(AnnouncementResponse.class);
    }

    /**
     * URI 빌더 - 모든 파라미터 처리
     */
    private URI buildUri(UriBuilder uriBuilder, AnnouncementSearchParams params) {
        uriBuilder.path("/getAnnouncementInformation01")
                .queryParam("serviceKey", pubDataProperties.getKey())
                .queryParam("returnType", "json");

        // 기본 페이징 파라미터
        if (params.page() != null) {
            uriBuilder.queryParam("page", params.page());
        }
        if (params.perPage() != null) {
            uriBuilder.queryParam("perPage", params.perPage());
        }

        // 조건 파라미터들 (선택적으로 추가)
        addQueryParamIfPresent(uriBuilder, "cond[intg_pbanc_yn::EQ]", params.intgPbancYn());
        addQueryParamIfPresent(uriBuilder, "cond[intg_pbanc_biz_nm::LIKE]", params.intgPbancBizNm());
        addQueryParamIfPresent(uriBuilder, "cond[biz_pbanc_nm::LIKE]", params.bizPbancNm());
        addQueryParamIfPresent(uriBuilder, "cond[supt_biz_clsfc::LIKE]", params.suptBizClsfc());
        addQueryParamIfPresent(uriBuilder, "cond[aply_trgt_ctnt::LIKE]", params.aplyTrgtCtnt());
        addQueryParamIfPresent(uriBuilder, "cond[supt_regin::LIKE]", params.suptRegin());
        addQueryParamIfPresent(uriBuilder, "cond[pbanc_rcpt_bgng_dt::GTE]", params.pbancRcptBgngDt());
        addQueryParamIfPresent(uriBuilder, "cond[pbanc_rcpt_end_dt::LTE]", params.pbancRcptEndDt());
        addQueryParamIfPresent(uriBuilder, "cond[aply_trgt::LIKE]", params.aplyTrgt());
        addQueryParamIfPresent(uriBuilder, "cond[biz_enyy::LIKE]", params.bizEnyy());
        addQueryParamIfPresent(uriBuilder, "cond[biz_trgt_age::LIKE]", params.bizTrgtAge());
        addQueryParamIfPresent(uriBuilder, "cond[prfn_matr::LIKE]", params.prfnMatr());
        addQueryParamIfPresent(uriBuilder, "cond[rcrt_prgs_yn::EQ]", params.rcrtPrgsYn());

        return uriBuilder.build();
    }

    /**
     * 값이 존재하는 경우에만 쿼리 파라미터 추가
     */
    private void addQueryParamIfPresent(UriBuilder uriBuilder, String name, String value) {
        if (StringUtils.hasText(value)) {
            uriBuilder.queryParam(name, value);
        }
    }
}