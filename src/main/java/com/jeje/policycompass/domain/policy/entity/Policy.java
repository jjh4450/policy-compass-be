package com.jeje.policycompass.domain.policy.entity;

import com.jeje.policycompass.domain.policy.ApplicationStatus;
import com.jeje.policycompass.domain.policy.ProjectField;
import com.jeje.policycompass.global.common.UuidBaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.domain.Vector;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Policy extends UuidBaseEntity {
    @Column(name = "PROJECT_NAME", nullable = false)
    private String projectName;

    @Column(name = "ORGANIZATION", nullable = false, length = 200)
    private String organization;

    @Column(name = "APPLICATION_START_DATE")
    private LocalDate applicationStartDate;

    @Column(name = "APPLICATION_END_DATE")
    private LocalDate applicationEndDate;

    @Column(name = "PROJECT_START_DATE")
    private LocalDate projectStartDate;

    @Column(name = "PROJECT_END_DATE")
    private LocalDate projectEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "APPLICATION_STATUS", columnDefinition = "VARCHAR2(20 CHAR)")
    private ApplicationStatus applicationStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "FIELD_CODE", columnDefinition = "VARCHAR2(20 CHAR)")
    private ProjectField projectField;

    @Lob
    @Column(name = "DESCRIPTION", columnDefinition = "CLOB")
    private String description;

    @Column(name = "the_embedding")
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 768) // 벡터 차원
    private float[] embedding;

    @Column(name = "APPLICATION_URL")
    private String applicationUrl;

    @Column(name = "BUDGET_AMOUNT", precision = 17, scale = 2)
    private BigDecimal budgetAmount;

    @Column(name = "SOURCE_API")
    private String sourceApi;

    public void updateProjectName(String projectName) {
        this.projectName = projectName;
    }

    public void updateOrganization(String organization) {
        this.organization = organization;
    }

    public void updateApplicationStartDate(LocalDate applicationStartDate) {
        this.applicationStartDate = applicationStartDate;
    }

    public void updateApplicationEndDate(LocalDate applicationEndDate) {
        this.applicationEndDate = applicationEndDate;
    }

    public void updateProjectStartDate(LocalDate projectStartDate) {
        this.projectStartDate = projectStartDate;
    }

    public void updateProjectEndDate(LocalDate projectEndDate) {
        this.projectEndDate = projectEndDate;
    }

    public void updateApplicationStatus(ApplicationStatus applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public void updateProjectField(ProjectField projectField) {
        this.projectField = projectField;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public void updateApplicationUrl(String applicationUrl) {
        this.applicationUrl = applicationUrl;
    }

    public void updateBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    public void updateSourceApi(String sourceApi) {
        this.sourceApi = sourceApi;
    }
}
