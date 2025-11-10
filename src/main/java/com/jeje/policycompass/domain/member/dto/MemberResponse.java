package com.jeje.policycompass.domain.member.dto;

import com.jeje.policycompass.domain.auth.Role;
import com.jeje.policycompass.domain.member.Gender;
import com.jeje.policycompass.domain.member.entity.Member;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class MemberResponse {
    private UUID id;
    private String email;
    private String nickName;
    private LocalDate birth;
    private Gender gender;
    private String region;
    private String profileImageUrl;
    private String description;
    private Role role;
    private LocalDateTime createdAt;


    public static MemberResponse fromEntity(Member member) {
        return MemberResponse.builder()
                .id(member.getId())
                .email(member.getEmail())
                .nickName(member.getNickName())
                .birth(member.getBirth())
                .gender(member.getGender())
                .region(member.getRegion())
                .profileImageUrl(member.getProfileImageUrl())
                .description(member.getDescription())
                .role(member.getRole())
                .createdAt(LocalDateTime.now())
                .build();
    }

}
