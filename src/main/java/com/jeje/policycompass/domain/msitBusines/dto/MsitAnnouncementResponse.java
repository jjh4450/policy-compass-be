package com.jeje.policycompass.domain.msitBusines.dto;

import java.util.List;

/**
 * MSIT 공고 조회 API 응답 전체
 */
public record MsitAnnouncementResponse(
        String resultCode,
        String resultMsg,
        int numOfRows,
        int pageNo,
        int totalCount,
        List<MsitAnnouncementItem> items
) {
}