package com.jeje.policycompass.debug;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DebugAiChatController {

    private final ChatClient chatClient;

    public DebugAiChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @PostMapping(value = "/chat", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> chat(
            @AuthenticationPrincipal OidcUser user,
            @RequestBody String prompt) {
        // AI에게 prompt 보내고 답변 받기
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return ResponseEntity.ok(response);
    }
}
