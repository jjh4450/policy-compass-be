package com.jeje.policycompass.domain.company;

import com.jeje.policycompass.domain.company.dto.CompanyRequest;
import com.jeje.policycompass.domain.company.dto.CompanyResponse;
import com.jeje.policycompass.domain.company.entity.Company;
import com.jeje.policycompass.domain.company.infrastructure.CompanyRepository;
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
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;

    @Qualifier("googleGenAiTextEmbedding")
    private final EmbeddingModel embeddingModel;

    public CompanyResponse createCompany(CompanyRequest request) {
        // 1. 회사 설명 생성
        String description = buildCompanyDescription(request);

        // 2. 임베딩 벡터 생성
        float[] embedding = createEmbedding(description);

        // 3. Entity 생성 및 저장
        Company company = request.toEntity(description, embedding);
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

        String description = buildCompanyDescription(request);

        return CompanyResponse.fromEntity(company);
    }

    public void deleteCompany(UUID companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new GeneralException(CompanyErrorCode.COMPANY_NOT_FOUND));
        companyRepository.delete(company);
    }

    /**
     * 임베딩 벡터를 생성합니다.
     *
     * @param text 임베딩할 텍스트
     * @return 임베딩 벡터 (float 배열)
     */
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
     * 벡터 검색 최적화를 위한 회사 설명을 구조화하여 생성합니다.
     *
     * @param request 회사 생성/수정 요청 정보
     * @return 구조화된 회사 설명
     */
    private String buildCompanyDescription(CompanyRequest request) {
        StringBuilder sb = new StringBuilder();

        // 1. 기본 정보
        sb.append("[기업명]\n").append(request.name()).append("\n\n");

        // 2. 사업 분야
        if (request.businessSector() != null) {
            sb.append("[사업 분야]\n")
                    .append(request.businessSector().getName())  // 한글명 사용
                    .append(" (")
                    .append(request.businessSector().getCode())  // 코드도 함께 표시
                    .append(")")
                    .append("\n\n");
        }

        // 3. 기업 규모 및 인력
        sb.append("[기업 규모]\n");
        if (request.companySize() != null) {
            sb.append("기업 크기: ").append(request.companySize().getDescription()).append("\n");
        }
        if (request.employeesCount() != null) {
            sb.append("직원 수: ").append(request.employeesCount()).append("명\n");
        }
        if (request.revenueAmount() != null) {
            sb.append("매출액: ").append(request.revenueAmount()).append("원\n");
        }
        sb.append("\n");

        // 4. 지역 정보
        if (request.region() != null) {
            sb.append("[소재지]\n")
                    .append(request.region())
                    .append("\n\n");
        }

        // 5. 설립일
        if (request.establishedDate() != null) {
            sb.append("[설립일]\n").append(request.establishedDate()).append("\n\n");
        }

        // 6. 사업자등록번호
        if (request.bizRegNo() != null && !request.bizRegNo().isBlank()) {
            sb.append("[사업자등록번호]\n").append(request.bizRegNo()).append("\n");
        }

        return sb.toString();
    }
}