package com.jeje.policycompass.domain.kstartup;

import com.jeje.policycompass.domain.kstartup.dto.AnnouncementResponse;
import com.jeje.policycompass.global.config.PubDataProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class KstartupService {

    @Qualifier("kstartupWebClient")
    private final WebClient kstartupWebClient;

    private final PubDataProperties pubDataProperties;

    /**
     * 창업지원 공고 목록 조회
     *
     * @param page 페이지 번호
     * @param perPage 페이지당 데이터 수
     * @return 공고 정보 응답
     */
    public Mono<AnnouncementResponse> getAnnouncements(int page, int perPage) {

        return kstartupWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/getAnnouncementInformation01")
                        .queryParam("serviceKey", pubDataProperties.getKey())
                        .queryParam("page", page)
                        .queryParam("perPage", perPage)
                        .queryParam("returnType", "json")
                        .build())
                .retrieve()
                .bodyToMono(AnnouncementResponse.class);
    }
}
