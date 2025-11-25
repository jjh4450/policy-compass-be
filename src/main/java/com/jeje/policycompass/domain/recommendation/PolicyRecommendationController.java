package com.jeje.policycompass.domain.recommendation;

import com.jeje.policycompass.domain.policy.dto.PolicyResponse;
import com.jeje.policycompass.domain.policy.entity.Policy;
import com.jeje.policycompass.global.response.ApiResponseForm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/policies/recommend")
@RequiredArgsConstructor
public class PolicyRecommendationController {

    private final PolicyRecommendationService recommendationService;

    /**
     * 기업 정보 기반 정책 추천 (기본 or 임계값 적용)
     * GET /policies/recommend/{companyId}?threshold=0.6
     */
    @Operation(summary = "회사 임베딩 기반 정책 추천 (전체)", description = "threshold 파라미터가 있으면 임계값 이상의 정책을, 없으면 상위 10개를 추천합니다.")
    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponseForm<List<PolicyResponse>>> recommendPolicies(
            @PathVariable UUID companyId,
            @Parameter(description = "유사도 임계값 (예: 0.5). 생략 시 기본 상위 10개 추천")
            @RequestParam(required = false) Double threshold
    ) {
        List<Policy> policies;

        if (threshold != null) {
            policies = recommendationService.recommendPoliciesWithThreshold(companyId, threshold);
        } else {
            policies = recommendationService.recommendPolicies(companyId);
        }

        return ResponseEntity.ok(ApiResponseForm.success(toPolicyResponses(policies), "정책 추천 완료"));
    }

    /**
     * 현재 신청 가능한 정책만 추천
     * GET /policies/recommend/{companyId}/open
     */
    @Operation(summary = "현재 신청 가능한 정책 추천", description = "마감되지 않은 정책 중 회사와 유사한 정책을 추천합니다.")
    @GetMapping("/{companyId}/open")
    public ResponseEntity<ApiResponseForm<List<PolicyResponse>>> recommendOpenPolicies(
            @PathVariable UUID companyId
    ) {
        List<Policy> policies = recommendationService.recommendOpenPolicies(companyId);
        return ResponseEntity.ok(ApiResponseForm.success(toPolicyResponses(policies), "신청 가능한 정책 추천 완료"));
    }

    /**
     * 키워드 + 기업 정보 복합 추천
     * GET /policies/recommend/{companyId}/keyword?q=AI지원&threshold=0.5
     */
    @Operation(summary = "키워드 포함 맞춤 정책 추천", description = "회사 정보에 사용자의 추가 요구사항(키워드)을 반영하여 정책을 추천합니다.")
    @GetMapping("/{companyId}/keyword")
    public ResponseEntity<ApiResponseForm<List<PolicyResponse>>> recommendPoliciesWithKeyword(
            @PathVariable UUID companyId,
            @Parameter(description = "추가 요구사항 키워드", required = true)
            @RequestParam("q") String keyword,
            @Parameter(description = "유사도 임계값 (기본값: 0.4)")
            @RequestParam(defaultValue = "0.4") double threshold
    ) {
        List<Policy> policies = recommendationService.recommendOpenPoliciesWithKeyWord(companyId, keyword, threshold);
        return ResponseEntity.ok(ApiResponseForm.success(toPolicyResponses(policies), "키워드 기반 정책 추천 완료"));
    }

    private List<PolicyResponse> toPolicyResponses(List<Policy> policies) {
        return policies.stream()
                .map(PolicyResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 키워드 기반으로 현재 신청 가능한 정책만 추천
     * GET /policies/recommend/open/keyword?q=AI
     */
    @Operation(
            summary = "키워드 기반 신청 가능 정책 추천",
            description = "사용자가 입력한 키워드를 기반으로 현재 신청 가능한 정책만 추천합니다."
    )
    @GetMapping("/open/keyword")
    public ResponseEntity<ApiResponseForm<List<PolicyResponse>>> recommendOpenPoliciesOnlyKeyword(
            @Parameter(description = "추가 요구사항 키워드", required = true)
            @RequestParam("q") String keyword
    ) {
        List<Policy> policies = recommendationService.recommendOpenPoliciesOnlyKeyWord(keyword);
        return ResponseEntity.ok(ApiResponseForm.success(toPolicyResponses(policies), "키워드 기반 신청 가능 정책 추천 완료"));
    }
}