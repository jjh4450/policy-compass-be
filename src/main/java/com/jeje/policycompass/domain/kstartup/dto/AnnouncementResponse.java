package com.jeje.policycompass.domain.kstartup.dto;

import java.util.List;

public record AnnouncementResponse(
        int currentCount,
        List<AnnouncementItem> data,
        int matchCount,
        int page,
        int perPage,
        int totalCount
) {
}
