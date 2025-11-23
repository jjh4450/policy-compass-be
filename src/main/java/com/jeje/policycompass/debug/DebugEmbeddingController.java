package com.jeje.policycompass.debug;

import lombok.AllArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@AllArgsConstructor
public class DebugEmbeddingController {

    private final EmbeddingModel embeddingModel;

    @PostMapping(value = "/embed", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<float[]> embed(
            @AuthenticationPrincipal OidcUser user,
            @RequestBody String text) {

        // 텍스트를 임베딩 벡터로 변환
        EmbeddingResponse response = embeddingModel.call(
                new EmbeddingRequest(List.of(text), null)
        );

        // 첫 번째 임베딩 벡터 추출
        float[] embedding = response.getResults().get(0).getOutput();

        return ResponseEntity.ok(embedding);
    }
}
