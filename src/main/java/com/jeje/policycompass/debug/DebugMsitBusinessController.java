package com.jeje.policycompass.debug;

import com.jeje.policycompass.domain.msitBusines.MsitBusinessService;
import com.jeje.policycompass.domain.msitBusines.dto.MsitAnnouncementResponse;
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
@RequestMapping("/api/debug/msit-business")
public class DebugMsitBusinessController {

    private final MsitBusinessService msitAnnouncementService;

    /**
     * MSIT 공고 검색 API
     */
    @GetMapping("/announcements")
    public Mono<MsitAnnouncementResponse> getAnnouncements(
            @AuthenticationPrincipal OidcUser user,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int numOfRows
    ) {
        return msitAnnouncementService.getAnnouncements(pageNo, numOfRows);
    }

}
