package com.jeje.policycompass.domain.kstartup;

import com.jeje.policycompass.domain.ai.PolicyAnalysisService;
import com.jeje.policycompass.domain.kstartup.dto.AnnouncementItem;
import com.jeje.policycompass.domain.policy.ApplicationStatus;
import com.jeje.policycompass.domain.policy.ProjectField;
import com.jeje.policycompass.domain.policy.entity.Policy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Vector;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class KStartupPolicyMapper {

    private final PolicyAnalysisService analysisService;

    @Qualifier("googleGenAiTextEmbedding")
    private final EmbeddingModel embeddingModel;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    public Policy toEntity(AnnouncementItem item) {
        // 1. 날짜 파싱
        LocalDate startDate = parseDateSafe(item.pbanc_rcpt_bgng_dt());
        LocalDate endDate = parseDateSafe(item.pbanc_rcpt_end_dt());

        // 2. AI 분석 호출 (분야 분류 + 내용 요약 + 타겟 분석)
        PolicyAnalysisService.AnalysisResult aiResult = analysisService.analyze(
                item.biz_pbanc_nm(),        // 제목
                item.supt_biz_clsfc(),      // 카테고리
                item.pbanc_ctnt(),          // 내용
                item.aply_trgt(),           // 대상(요약)
                item.biz_trgt_age(),        // 연령
                item.aply_trgt_ctnt()       // 대상 상세
        );

        // 3. 필드 매핑
        ProjectField field;
        try {
            field = ProjectField.from(aiResult.fieldCode());
        } catch (Exception e) {
            field = ProjectField.ETC;
        }

        // 4. Description 구성 (벡터 검색 최적화를 위한 구조화)
        String optimizedDescription = buildDescription(aiResult, item.pbanc_ctnt());

        float[] embeddingVector = createEmbedding(optimizedDescription);

        ApplicationStatus status = determineStatus(item.rcrt_prgs_yn(), startDate, endDate);

        return Policy.builder()
                .projectName(item.biz_pbanc_nm())
                .organization(resolveOrganization(item))
                .applicationStartDate(startDate)
                .applicationEndDate(endDate)
                .projectStartDate(null)
                .projectEndDate(null)
                .applicationStatus(status)
                .projectField(field)
                .description(optimizedDescription) // AI가 정제한 설명
                .embedding(embeddingVector)
                .applicationUrl(resolveUrl(item))
                .budgetAmount(BigDecimal.ZERO)
                .sourceApi("K-STARTUP")
                .build();
    }

    private float[] createEmbedding(String text) {
        try {
            EmbeddingResponse response = embeddingModel.call(
                    new EmbeddingRequest(List.of(text), null)
            );

            return response.getResults().getFirst().getOutput();
        } catch (Exception e) {
            log.error("임베딩 생성 실패!", e);
            return new float[1536]; // fallback
        }
    }

    /**
     * 벡터 임베딩을 위해 [요약] - [대상] - [원문] 순으로 설명 필드를 구성
     */
    private String buildDescription(PolicyAnalysisService.AnalysisResult aiResult, String rawContent) {
        StringBuilder sb = new StringBuilder();

        // 1. 핵심 요약 (가장 중요)
        sb.append("[사업 개요]\n").append(aiResult.summary()).append("\n\n");

        // 2. 지원 대상 (가장 중요 - 검색 매칭용)
        sb.append("[신청 자격 및 대상]\n").append(aiResult.targetAnalysis()).append("\n\n");

        // 3. 원문 내용 (상세 정보 보존용 - 너무 길면 AI 분석에서 잘렸을 수 있으므로 뒤에 붙임)
        // 필요하다면 원문은 길이를 제한해서 붙이거나 생략 가능
        if (rawContent != null && !rawContent.isBlank()) {
            sb.append("[상세 내용(원문)]\n").append(rawContent);
        }

        return sb.toString();
    }

    private LocalDate parseDateSafe(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return LocalDate.parse(dateStr.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private ApplicationStatus determineStatus(String statusStr, LocalDate start, LocalDate end) {
        if (statusStr != null && !statusStr.isBlank()) {
            try { return ApplicationStatus.fromDisplayName(statusStr); } catch (Exception ignored) {}
        }
        LocalDate now = LocalDate.now();
        if (end != null && now.isAfter(end)) return ApplicationStatus.CLOSED;
        if (start != null && now.isBefore(start)) return ApplicationStatus.SCHEDULED;
        return ApplicationStatus.RECRUITING;
    }

    private String resolveOrganization(AnnouncementItem item) {
        return (item.sprv_inst() != null && !item.sprv_inst().isBlank()) ? item.sprv_inst() : item.pbanc_ntrp_nm();
    }

    private String resolveUrl(AnnouncementItem item) {
        return (item.detl_pg_url() != null && !item.detl_pg_url().isBlank()) ? item.detl_pg_url() : item.biz_aply_url();
    }
}