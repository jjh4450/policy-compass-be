package com.jeje.policycompass.domain.kstartup;

import com.jeje.policycompass.domain.kstartup.KstartupService;
import com.jeje.policycompass.global.response.ApiResponseForm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/kstartup")
@Tag(name = "K-Startup Admin", description = "K-Startup 공고 수집 및 AI 분석 관리 API")
public class KstartupAdminController {

    private final KstartupService kstartupService; // Repository 제거됨

    @Operation(summary = "K-Startup 공고 단일 페이지 수집", description = "특정 페이지의 공고를 가져와 AI 분석 후 DB에 저장합니다.")
    @PostMapping("/fetch")
    public Mono<ResponseEntity<ApiResponseForm<Integer>>> fetchAndSavePage(
            @Parameter(description = "페이지 번호", example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "페이지당 데이터 수", example = "10") @RequestParam(defaultValue = "10") int perPage
    ) {
        // Service가 모든 작업(Fetch + Save)을 처리하고 저장된 엔티티 리스트를 반환
        return kstartupService.fetchAndSavePolicies(page, perPage)
                .map(savedPolicies -> ResponseEntity.ok(ApiResponseForm.success(
                        savedPolicies.size(),
                        String.format("%d페이지의 공고 %d건을 성공적으로 수집 및 저장했습니다.", page, savedPolicies.size())
                )));
    }

    @Operation(summary = "K-Startup 공고 범위 수집 (실시간 스트리밍)",
            description = "범위 페이지 공고를 수집/저장하며, 저장되는 즉시 로그를 실시간으로 반환합니다(SSE).")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> fetchAndSaveRangeStream(
            @Parameter(description = "시작 페이지", example = "1") @RequestParam(defaultValue = "1") int startPage,
            @Parameter(description = "종료 페이지", example = "3") @RequestParam(defaultValue = "3") int endPage,
            @Parameter(description = "페이지당 데이터 수", example = "10") @RequestParam(defaultValue = "10") int perPage
    ) {
        // Service에서 이미 저장까지 완료된 Policy 객체가 스트림으로 넘어옴
        return kstartupService.fetchAndSavePoliciesStream(startPage, endPage, perPage)
                .map(savedPolicy -> String.format(
                        "[저장완료] ID:%s | 분야:%s | 제목:%s", // ID 타입에 따라 포맷팅 (%d or %s)
                        savedPolicy.getId(),
                        savedPolicy.getProjectField().toValue(),
                        savedPolicy.getProjectName()
                ));
    }
}