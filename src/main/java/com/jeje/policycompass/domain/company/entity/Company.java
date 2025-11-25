package com.jeje.policycompass.domain.company.entity;

import com.jeje.policycompass.domain.company.BusinessSector;
import com.jeje.policycompass.domain.company.CompanySize;
import com.jeje.policycompass.domain.region.Region;
import com.jeje.policycompass.global.common.UuidBaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "COMPANY")
//@SQLDelete(sql = "UPDATE ENTERPRISE SET is_deleted = true WHERE TBLKEY = ?")
//@Where(clause = "is_deleted = false")
public class Company extends UuidBaseEntity {

    @Column(name = "NAME", nullable = false, length = 200)
    private String name;

    @Column(name = "BIZ_REG_NO", unique = true, length = 20)
    private String bizRegNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "COMPANY_SIZE", columnDefinition = "VARCHAR2(30 CHAR)")
    private CompanySize companySize;

    @ElementCollection
    @CollectionTable(
            name = "company_region",
            joinColumns = @JoinColumn(name = "company_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "REGION", columnDefinition = "VARCHAR2(30 CHAR)")
    private List<Region> region;

    @Enumerated(EnumType.STRING)
    @Column(name = "SECTOR_CODE", columnDefinition = "VARCHAR2(30 CHAR)")
    private BusinessSector businessSector;

    @Column(name = "ESTABLISHED_DATE")
    private LocalDate establishedDate;

    @Column(name = "EMPLOYEES_COUNT")
    private Integer employeesCount;

    @Column(name = "REVENUE_AMOUNT", precision = 15, scale = 2)
    private BigDecimal revenueAmount;

    @Lob
    @Column(name = "DESCRIPTION", columnDefinition = "CLOB")
    private String description;

    @Column(name = "EMBEDDING")
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 768) // 벡터 차원
    private float[] embedding;

    public void updateName(String name) {
        this.name = name;
    }

    public void updateCompanySize(CompanySize companySize) {
        this.companySize = companySize;
    }

    public void updateBizRegNo(String bizRegNo) {
        this.bizRegNo = bizRegNo;
    }

    public void updateRegion(List<Region> region) {
        if (this.region == null) {
            this.region = new ArrayList<>();
        }
        this.region.clear();
        this.region.addAll(region);
    }

    public void updateEmployeesCount(Integer employeesCount) {
        this.employeesCount = employeesCount;
    }

    public void updateBusinessSector(BusinessSector businessSector) {
        this.businessSector = businessSector;
    }

    public void updateRevenueAmount(BigDecimal revenueAmount) {
        this.revenueAmount = revenueAmount;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public void updateEmbedding(float[] embedding) {
        this.embedding = embedding;
    }

//    public void updateRevenueAmount(String revenueAmount){
//        this.revenueAmount = new BigDecimal(revenueAmount);
//    }
}