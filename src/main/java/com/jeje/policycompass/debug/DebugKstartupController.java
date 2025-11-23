package com.jeje.policycompass.debug;

import com.jeje.policycompass.domain.kstartup.KstartupService;
import com.jeje.policycompass.domain.kstartup.dto.AnnouncementResponse;
import com.jeje.policycompass.domain.kstartup.dto.AnnouncementSearchParams;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/debug/kstartup")
public class DebugKstartupController {
    private final KstartupService startupAnnouncementService;

    /**
     * 창업지원사업 공고 조회 API
     */
    @GetMapping("/announcements")
    public Mono<AnnouncementResponse> getStartupAnnouncements(
            @AuthenticationPrincipal OidcUser user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int perPage,
            @RequestParam(required = false) String bizName,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String applyTarget,
            @RequestParam(required = false) String businessYear,
            @RequestParam(required = false) String progressYN
    ) {

        AnnouncementSearchParams params = AnnouncementSearchParams.builder()
                .page(page)
                .perPage(perPage)
                .bizPbancNm(bizName)
                .suptRegin(region)
                .aplyTrgt(applyTarget)
                .bizEnyy(businessYear)
                .rcrtPrgsYn(progressYN)
                .build();

        return startupAnnouncementService.getAnnouncements(params);
    }
}
