package com.jeje.policycompass.domain.company.dto;

import com.jeje.policycompass.domain.company.BusinessSector;
import com.jeje.policycompass.domain.company.CompanySize;
import com.jeje.policycompass.domain.company.entity.Company;
import com.jeje.policycompass.domain.region.Region;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Builder
public record CompanyRequest(
        String name,
        String bizRegNo,
        CompanySize companySize,
        List<Region> region,
        BusinessSector businessSector,
        LocalDate establishedDate,
        Integer employeesCount,
        BigDecimal revenueAmount
) {
    public Company toEntity(String description, float[] embedding) {
        return Company.builder()
                .name(this.name)
                .bizRegNo(this.bizRegNo)
                .companySize(this.companySize)
                .region(this.region)
                .businessSector(this.businessSector)
                .establishedDate(this.establishedDate)
                .employeesCount(this.employeesCount)
                .revenueAmount(this.revenueAmount)
                .description(description)
                .embedding(embedding)
                .build();
    }
}