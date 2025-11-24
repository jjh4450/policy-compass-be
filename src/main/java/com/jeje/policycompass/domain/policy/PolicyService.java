package com.jeje.policycompass.domain.policy;

import com.jeje.policycompass.domain.policy.dto.PolicyResponse;
import com.jeje.policycompass.domain.policy.entity.Policy;
import com.jeje.policycompass.domain.policy.infrastructure.PolicyRepository;
import com.jeje.policycompass.global.response.GeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository policyRepository;

    public PolicyResponse getPolicy(UUID id) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new GeneralException(PolicyErrorCode.POLICY_NOT_FOUND));

        return PolicyResponse.fromEntity(policy);
    }

    public Page<PolicyResponse> getPolicies(Pageable pageable) {
        return policyRepository.findAll(pageable)
                .map(PolicyResponse::fromEntity);
    }

}
