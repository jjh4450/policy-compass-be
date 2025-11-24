package com.jeje.policycompass.domain.ai;

import com.jeje.policycompass.domain.policy.ProjectField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PolicyAnalysisService {

    private final ChatClient chatClient;

    public PolicyAnalysisService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public AnalysisResult analyze(String title, String category, String content,
                                  String targetStr, String targetAge, String targetContent) {

        // 입력 데이터 조합 (토큰 절약 및 문맥 제공)
        String combinedInput = String.format("""
                        [기본 정보]
                        - 제목: %s
                        - 카테고리: %s
                        
                        [지원 대상 원문]
                        - 대상: %s
                        - 연령: %s
                        - 상세 조건: %s
                        
                        [사업 내용 원문(일부)]
                        %s
                        """,
                title, category,
                targetStr, targetAge, targetContent,
                (content != null && content.length() > 1000) ? content.substring(0, 1000) + "..." : content
        );

        String systemPrompt = String.format("""
                너는 '스타트업 정책 데이터 분석가'이자 '검색 엔진 최적화(SEO) 전문가'야.
                주어진 정보를 바탕으로 다음 3가지를 분석하여 **반드시 JSON**으로 반환해.
                
                1. **fieldCode**: 아래 목록 중 가장 적합한 코드 1개
                   (%s)
                
                2. **summary**: 정책의 핵심 혜택과 내용을 3~4문장으로 요약. 
                   (벡터 검색 시 '지원 내용' 매칭이 잘 되도록 구체적인 명사 위주로 서술)
                
                3. **targetAnalysis**: 누가 지원할 수 있는지 명확하게 분석.
                   (업력, 지역, 연령, 제외 대상 등을 포함하여 사용자가 '나에게 맞는 정책인가?'를 판단할 수 있게 서술)
                
                [JSON 응답 예시]
                {
                  "fieldCode": "RND",
                  "summary": "AI 기반 스타트업을 위한 기술 개발 자금 최대 1억 원 지원. 시제품 제작 및 특허 출원 비용 포함.",
                  "targetAnalysis": "서울 소재 3년 미만 초기 창업기업. 대학생 및 예비 창업자 포함. 단, 유흥업 등 일부 업종 제외."
                }
                """, ProjectField.compactDisplayMap());

        try {
            return chatClient.prompt()
                    .system(systemPrompt)
                    .user(combinedInput)
                    .call()
                    .entity(AnalysisResult.class);

        } catch (Exception e) {
            log.error("AI 분석 실패 - 제목: {}, 오류: {}", title, e.getMessage());
            // 실패 시 기본값 반환 (원문 데이터 활용)
            return new AnalysisResult(
                    "ETC",
                    "내용 요약 실패 (원문 참조)",
                    "대상 분석 실패 (원문 참조)"
            );
        }
    }

    /**
     * AI 분석 결과 DTO
     * - fieldCode: Enum 매핑용 코드
     * - summary: 정책 핵심 내용 요약
     * - targetAnalysis: 신청 대상 및 조건 상세 분석
     */
    public record AnalysisResult(
            String fieldCode,
            String summary,
            String targetAnalysis
    ) {
    }
}