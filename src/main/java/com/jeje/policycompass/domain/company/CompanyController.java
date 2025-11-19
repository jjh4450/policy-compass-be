package com.jeje.policycompass.domain.company;

import com.jeje.policycompass.domain.company.dto.CompanyRequest;
import com.jeje.policycompass.domain.company.dto.CompanyResponse;
import com.jeje.policycompass.global.response.ApiResponseForm;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping
    public ResponseEntity<ApiResponseForm<CompanyResponse>> createCompany(@RequestBody CompanyRequest request) {
        CompanyResponse response = companyService.createCompany(request);
        return ResponseEntity.ok(ApiResponseForm.created(response, "회사 정보가 성공적으로 생성되었습니다."));
    }

    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponseForm<CompanyResponse>> getCompanyById(@PathVariable UUID companyId) {
        CompanyResponse response = companyService.getCompanyById(companyId);
        return ResponseEntity.ok(ApiResponseForm.success(response, "회사 정보 조회 성공."));
    }

    @GetMapping
    public ResponseEntity<ApiResponseForm<List<CompanyResponse>>> getAllCompanies() {
        List<CompanyResponse> response = companyService.getAllCompanies();
        return ResponseEntity.ok(ApiResponseForm.success(response, "모든 회사 정보 조회 성공."));
    }

    @PutMapping("/{companyId}")
    public ResponseEntity<ApiResponseForm<CompanyResponse>> updateCompany(
            @PathVariable UUID companyId,
            @RequestBody CompanyRequest request
    ) {
        CompanyResponse response = companyService.updateCompany(companyId, request);
        return ResponseEntity.ok(ApiResponseForm.success(response, "회사 정보가 성공적으로 업데이트되었습니다."));
    }

    @DeleteMapping("/{companyId}")
    public ResponseEntity<ApiResponseForm<Void>> deleteCompany(@PathVariable UUID companyId) {
        companyService.deleteCompany(companyId);
        return ResponseEntity.ok(ApiResponseForm.success(null, "회사 정보가 성공적으로 삭제되었습니다."));
    }
}