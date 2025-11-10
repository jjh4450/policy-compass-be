package com.jeje.policycompass.domain.auth.dto;

import com.jeje.policycompass.domain.member.Gender;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import org.hibernate.validator.constraints.URL;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;

@Getter
@Builder
@Validated
public class MemberRequest {
    @URL(protocol = "https")
    @Builder.Default
    private String profileImageUrl = "https://achiva-bucket.s3.ap-northeast-2.amazonaws.com/default-profile-image.png";
    @NotNull
    private LocalDate birth;
    private Gender gender;
    @Size(max = 50)
    private String region;
}
