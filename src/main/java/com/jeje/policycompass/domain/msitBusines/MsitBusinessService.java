package com.jeje.policycompass.domain.msitBusines;

import com.jeje.policycompass.domain.msitBusines.dto.MsitAnnouncementResponse;
import com.jeje.policycompass.global.config.PubDataProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class MsitBusinessService {
    private final @Qualifier("msitWebClient") WebClient msitWebClient;

    private final PubDataProperties pubDataProperties;

    /**
     * MSIT 공고 목록 조회 서비스
     *
     * @param pageNo    페이지 번호
     * @param numOfRows 페이지 당 데이터 수
     * @return MSIT 공고 응답 Mono
     */
    public Mono<MsitAnnouncementResponse> getAnnouncements(
            int pageNo,
            int numOfRows
    ) {
        return msitWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/businessAnnouncMentList")
                        .queryParam("serviceKey", pubDataProperties.getKey())
                        .queryParam("pageNo", pageNo)
                        .queryParam("numOfRows", numOfRows)
                        .queryParam("returnType", "json")
                        .build()
                )
                .retrieve()
                .bodyToMono(MsitAnnouncementResponse.class);
    }
}
