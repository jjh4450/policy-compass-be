package com.jeje.policycompass.domain.recommendation;

import com.jeje.policycompass.domain.company.CompanyErrorCode;
import com.jeje.policycompass.domain.company.entity.Company;
import com.jeje.policycompass.domain.company.infrastructure.CompanyRepository;
import com.jeje.policycompass.domain.policy.entity.Policy;
import com.jeje.policycompass.domain.policy.infrastructure.PolicyRepository;
import com.jeje.policycompass.global.response.GeneralException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class PolicyRecommendationService {

    private final PolicyRepository policyRepository;
    private final CompanyRepository companyRepository;


    @Qualifier("googleGenAiTextEmbedding")
    private final EmbeddingModel embeddingModel;

    private Company getCompany(UUID companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(()-> new GeneralException(CompanyErrorCode.COMPANY_NOT_FOUND));
    }

    /**
     * 기업 ID로 정책 추천
     */
    public List<Policy> recommendPolicies(UUID companyId) {

        var company = getCompany(companyId);

        if (company.getEmbedding() == null) {
            throw new IllegalStateException("Company embedding is null");
        }

        // float[] → String 변환
        String embeddingStr = VectorUtil.toVectorString(company.getEmbedding());
        return policyRepository.findSimilarPoliciesByEmbeddingString(embeddingStr, 10);
    }

    /**
     * 유사도 임계값 적용
     */
    public List<Policy> recommendPoliciesWithThreshold(
            UUID companyId,
            double similarityThreshold) {

        var company = getCompany(companyId);

        String embeddingStr = VectorUtil.toVectorString(company.getEmbedding());

        return policyRepository.findSimilarPoliciesWithThreshold(
                embeddingStr,
                similarityThreshold,
                20
        );
    }

    /**
     * 현재 신청 가능한 정책만 추천
     */
    public List<Policy> recommendOpenPolicies(UUID companyId) {
        var company = getCompany(companyId);

        String embeddingStr = VectorUtil.toVectorString(company.getEmbedding());

        return policyRepository.findSimilarOpenPolicies(embeddingStr, 10);
    }

    private float[] createEmbedding(String text) {
        try {
            EmbeddingResponse response = embeddingModel.call(
                    new EmbeddingRequest(List.of(text), null)
            );
            return response.getResults().getFirst().getOutput();
        } catch (Exception e) {
            log.error("회사 정보 임베딩 생성 실패!", e);
            return new float[1536]; // fallback - Google Gemini embedding 기본 차원
        }
    }

    /**
     * 문자열을 통한 정책 추천
     */
    public List<Policy> recommendOpenPoliciesWithKeyWord(UUID companyId, String keyword, double similarityThreshold) {
        var company = getCompany(companyId);
        String description = company.getDescription();
        String updatedDescription = description + "[세부 요청 사항]" + keyword;
        var createEmbedding  = createEmbedding(updatedDescription);

        return policyRepository.findSimilarPoliciesWithThreshold(
                VectorUtil.toVectorString(createEmbedding),
                similarityThreshold,
                20
        );
    }

    public List<Policy> recommendOpenPoliciesOnlyKeyWord(String keyword) {
        String updatedDescription = "[세부 요청 사항]" + keyword;
        var createEmbedding  = createEmbedding(updatedDescription);

        return policyRepository.findSimilarPoliciesWithThreshold(
                VectorUtil.toVectorString(createEmbedding),
                0.5,
                20
        );
    }
}