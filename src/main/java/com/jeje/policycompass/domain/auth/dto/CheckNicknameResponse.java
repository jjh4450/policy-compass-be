package com.jeje.policycompass.domain.auth.dto;

import lombok.Getter;

@Getter
public class CheckNicknameResponse {
    private final boolean available;

    public CheckNicknameResponse(boolean available) {
        this.available = available;
    }
}
