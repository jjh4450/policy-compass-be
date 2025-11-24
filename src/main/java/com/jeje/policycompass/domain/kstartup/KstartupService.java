package com.jeje.policycompass.domain.kstartup;

import com.jeje.policycompass.domain.kstartup.dto.AnnouncementItem;
import com.jeje.policycompass.domain.kstartup.dto.AnnouncementResponse;
import com.jeje.policycompass.domain.kstartup.dto.AnnouncementSearchParams;
import com.jeje.policycompass.domain.policy.entity.Policy;
import com.jeje.policycompass.domain.policy.infrastructure.PolicyRepository;
import com.jeje.policycompass.global.config.PubDataProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.net.URI;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KstartupService {

    @Qualifier("kstartupWebClient")
    private final WebClient kstartupWebClient;
    private final PubDataProperties pubDataProperties;
    private final KStartupPolicyMapper policyMapper;
    private final PolicyRepository policyRepository; // Service가 Repository를 담당

    /**
     * [단일 페이지 저장]
     * 수집 -> AI 매핑 -> DB 저장까지 완료 후 저장된 리스트 반환
     */
    public Mono<List<Policy>> fetchAndSavePolicies(int page, int perPage) {
        return fetchPolicies(page, perPage)
                .collectList() // 모든 변환이 끝날 때까지 대기
                .flatMap(policies -> Mono.fromCallable(() -> policyRepository.saveAll(policies))
                        .subscribeOn(Schedulers.boundedElastic())); // JPA Blocking 격리
    }

    /**
     * [범위 페이지 스트리밍 저장]
     * 수집 -> AI 매핑 -> DB 저장(건별)을 순차적으로 수행하며 결과 스트림 반환
     */
    public Flux<Policy> fetchAndSavePoliciesStream(int startPage, int endPage, int perPage) {
        return fetchPoliciesInRange(startPage, endPage, perPage)
                .flatMap(policy -> Mono.fromCallable(() -> policyRepository.save(policy))
                        .subscribeOn(Schedulers.boundedElastic()) // JPA Blocking 격리
                        .onErrorResume(e -> {
                            log.error("DB Save Failed for {}: {}", policy.getProjectName(), e.getMessage());
                            return Mono.empty(); // 저장 실패 시 해당 건만 스킵하고 계속 진행
                        })
                );
    }

    public Flux<Policy> fetchPolicies(int page, int perPage) {
        return getAnnouncements(page, perPage)
                .flatMapMany(response -> {
                    List<AnnouncementItem> items = response.data();
                    if (items == null || items.isEmpty()) {
                        return Flux.empty();
                    }
                    return Flux.fromIterable(items);
                })
                .flatMap(item -> Mono.fromCallable(() -> policyMapper.toEntity(item))
                                .subscribeOn(Schedulers.boundedElastic())
                                .onErrorResume(e -> {
                                    log.error("Policy mapping failed for item: {}", item.biz_pbanc_nm(), e);
                                    return Mono.empty();
                                }),
                        5
                );
    }

    public Flux<Policy> fetchPoliciesInRange(int startPage, int endPage, int perPage) {
        if (startPage > endPage) {
            return Flux.error(new IllegalArgumentException("Start page cannot be greater than end page"));
        }
        return Flux.range(startPage, endPage - startPage + 1)
                .concatMap(page -> {
                    log.info("Fetching page {}...", page);
                    return fetchPolicies(page, perPage);
                });
    }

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

        if (params.page() != null) uriBuilder.queryParam("page", params.page());
        if (params.perPage() != null) uriBuilder.queryParam("perPage", params.perPage());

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