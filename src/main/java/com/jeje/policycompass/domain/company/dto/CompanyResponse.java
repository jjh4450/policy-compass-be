package com.jeje.policycompass.domain.company.dto;

import com.jeje.policycompass.domain.company.BusinessSector;
import com.jeje.policycompass.domain.company.CompanySize;
import com.jeje.policycompass.domain.company.entity.Company;
import com.jeje.policycompass.domain.region.Region;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record CompanyResponse(
        UUID id,
        String name,
        String bizRegNo,
        CompanySize companySize,
        List<Region> region,
        BusinessSector businessSector,
        LocalDate establishedDate,
        Integer employeesCount,
        BigDecimal revenueAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CompanyResponse fromEntity(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .bizRegNo(company.getBizRegNo())
                .companySize(company.getCompanySize())
                .region(company.getRegion())
                .businessSector(company.getBusinessSector())
                .establishedDate(company.getEstablishedDate())
                .employeesCount(company.getEmployeesCount())
                .revenueAmount(company.getRevenueAmount())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }
}