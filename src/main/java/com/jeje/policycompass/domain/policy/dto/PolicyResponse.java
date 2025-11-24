package com.jeje.policycompass.domain.policy.dto;

import com.jeje.policycompass.domain.policy.ApplicationStatus;
import com.jeje.policycompass.domain.policy.ProjectField;
import com.jeje.policycompass.domain.policy.entity.Policy;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class PolicyResponse {

    private UUID id;
    private String projectName;
    private String organization;
    private LocalDate applicationStartDate;
    private LocalDate applicationEndDate;
    private LocalDate projectStartDate;
    private LocalDate projectEndDate;
    private ApplicationStatus applicationStatus;
    private ProjectField projectField;
    private String description;
    private String applicationUrl;
    private BigDecimal budgetAmount;
    private String sourceApi;

    /**
     * Converts Policy entity to PolicyResponse DTO using builder pattern.
     *
     * @param policy The Policy entity
     * @return PolicyResponse DTO
     */
    public static PolicyResponse fromEntity(Policy policy) {
        return PolicyResponse.builder()
                .id(policy.getId())
                .projectName(policy.getProjectName())
                .organization(policy.getOrganization())
                .applicationStartDate(policy.getApplicationStartDate())
                .applicationEndDate(policy.getApplicationEndDate())
                .projectStartDate(policy.getProjectStartDate())
                .projectEndDate(policy.getProjectEndDate())
                .applicationStatus(policy.getApplicationStatus())
                .projectField(policy.getProjectField())
                .description(policy.getDescription())
                .applicationUrl(policy.getApplicationUrl())
                .budgetAmount(policy.getBudgetAmount())
                .sourceApi(policy.getSourceApi())
                .build();
    }
}
