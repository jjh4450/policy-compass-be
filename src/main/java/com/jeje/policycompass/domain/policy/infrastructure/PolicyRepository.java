package com.jeje.policycompass.domain.policy.infrastructure;

import com.jeje.policycompass.domain.policy.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PolicyRepository extends JpaRepository<Policy, UUID> {
    /**
     * 벡터 유사도 검색 - 문자열로 변환된 벡터를 받음
     *
     * @param embeddingStr "[1.0, 2.0, 3.0, ...]" 형식의 문자열
     */
    @Query(value = """
        SELECT p.*
        FROM POLICY p
        WHERE p.EMBEDDING IS NOT NULL
        ORDER BY VECTOR_DISTANCE(p.EMBEDDING, TO_VECTOR(:embeddingStr), COSINE)
        FETCH FIRST :topK ROWS ONLY
        """, nativeQuery = true)
    List<Policy> findSimilarPoliciesByEmbeddingString(
            @Param("embeddingStr") String embeddingStr,
            @Param("topK") int topK);

    /**
     * 유사도 임계값 적용
     */
    @Query(value = """
        SELECT p.*
        FROM POLICY p
        WHERE p.EMBEDDING IS NOT NULL
          AND (1 - VECTOR_DISTANCE(p.EMBEDDING, TO_VECTOR(:embeddingStr), COSINE)) >= :threshold
        ORDER BY VECTOR_DISTANCE(p.EMBEDDING, TO_VECTOR(:embeddingStr), COSINE)
        FETCH FIRST :topK ROWS ONLY
        """, nativeQuery = true)
    List<Policy> findSimilarPoliciesWithThreshold(
            @Param("embeddingStr") String embeddingStr,
            @Param("threshold") double threshold,
            @Param("topK") int topK);

    /**
     * 현재 신청 가능한 정책만 검색
     */
    @Query(value = """
        SELECT p.*
        FROM POLICY p
        WHERE p.EMBEDDING IS NOT NULL
          AND p.APPLICATION_STATUS = 'RECRUITING'
          AND CURRENT_DATE BETWEEN p.APPLICATION_START_DATE AND p.APPLICATION_END_DATE
        ORDER BY VECTOR_DISTANCE(p.EMBEDDING, TO_VECTOR(:embeddingStr), COSINE)
        FETCH FIRST :topK ROWS ONLY
        """, nativeQuery = true)
    List<Policy> findSimilarOpenPolicies(
            @Param("embeddingStr") String embeddingStr,
            @Param("topK") int topK);
}

