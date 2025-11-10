package com.jeje.policycompass.domain.member.entity;

import com.jeje.policycompass.domain.auth.Role;
import com.jeje.policycompass.domain.member.Gender;
import com.jeje.policycompass.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Member extends BaseEntity {

    @Id
    UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String nickName;

    @URL(protocol = "https")
    @Builder.Default
    private String profileImageUrl = "https://achiva-bucket.s3.ap-northeast-2.amazonaws.com/default-profile-image.png";

    private LocalDate birth;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String region;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean pushEnabled;

    public void updateProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public void updateNickName(String nickName) {
        this.nickName = nickName;
    }

    public void updateBirth(LocalDate parse) {
        this.birth = parse;
    }

    public void updateGender(Gender gender) {
        this.gender = gender;
    }

    public void updateRegion(String region) {
        this.region = region;
    }

    public void updateDescription(String description) {
        this.description = description;
    }
}