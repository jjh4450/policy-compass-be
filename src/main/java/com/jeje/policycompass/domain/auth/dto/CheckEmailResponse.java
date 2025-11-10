package com.jeje.policycompass.domain.auth.dto;

import lombok.Getter;

@Getter
public class CheckEmailResponse {
    boolean available;

    public CheckEmailResponse(boolean available) {
        this.available = available;
    }
}
