package com.jeje.policycompass.domain.policy;

import com.jeje.policycompass.domain.policy.dto.PolicyResponse;
import com.jeje.policycompass.global.response.ApiResponseForm;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    /**
     * Returns a policy resource by id.
     *
     * @param id The UUID of the policy to retrieve
     * @return ApiResponseForm containing PolicyResponse
     */
    @Operation(summary = "정책 상세 조회")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseForm<PolicyResponse>> getPolicy(@PathVariable UUID id) {
        PolicyResponse response = policyService.getPolicy(id);
        return ResponseEntity.ok(ApiResponseForm.success(response, "정책 조회 성공"));
    }

    /**
     * Returns a paginated list of policies.
     *
     * @param pageable Paging info
     * @return ApiResponseForm containing Page<PolicyResponse>
     */
    @Operation(summary = "정책 전체 조회 - 페이징")
    @GetMapping
    public ResponseEntity<ApiResponseForm<Page<PolicyResponse>>> getPolicies(@ParameterObject Pageable pageable) {
        Page<PolicyResponse> response = policyService.getPolicies(pageable);
        return ResponseEntity.ok(ApiResponseForm.success(response, "정책 리스트 조회 성공"));
    }
}
