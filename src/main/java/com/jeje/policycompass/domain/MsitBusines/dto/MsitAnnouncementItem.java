package com.jeje.policycompass.domain.MsitBusines.dto;

/**
 * MSIT 공고 개별 항목
 */
public record MsitAnnouncementItem(
        String subject,
        String viewUrl,
        String deptName,
        String managerName,
        String managerTel,
        String pressDt,
        String fileName,
        String fileUrl
) {}