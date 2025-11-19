package com.jeje.policycompass.domain.company;

import com.jeje.policycompass.domain.company.dto.CompanyRequest;
import com.jeje.policycompass.domain.company.dto.CompanyResponse;
import com.jeje.policycompass.domain.company.entity.Company;
import com.jeje.policycompass.domain.company.infrastructure.CompanyRepository;
import com.jeje.policycompass.global.response.GeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyResponse createCompany(CompanyRequest request) {
        Company company = request.toEntity();
        Company savedCompany = companyRepository.save(company);
        return CompanyResponse.fromEntity(savedCompany);
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(UUID companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new GeneralException(CompanyErrorCode.COMPANY_NOT_FOUND));
        return CompanyResponse.fromEntity(company);
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll().stream()
                .map(CompanyResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public CompanyResponse updateCompany(UUID companyId, CompanyRequest request) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new GeneralException(CompanyErrorCode.COMPANY_NOT_FOUND));

        company.updateName(request.name());
        company.updateBizRegNo(request.bizRegNo());
        company.updateCompanySize(request.companySize());
        company.updateRegion(request.region());
        company.updateBusinessSector(request.businessSector());
        company.updateEmployeesCount(request.employeesCount());
        company.updateRevenueAmount(request.revenueAmount());

        return CompanyResponse.fromEntity(company);
    }

    public void deleteCompany(UUID companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new GeneralException(CompanyErrorCode.COMPANY_NOT_FOUND));
        companyRepository.delete(company);
    }
}