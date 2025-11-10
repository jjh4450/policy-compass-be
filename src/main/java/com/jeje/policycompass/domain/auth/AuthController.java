package com.jeje.policycompass.domain.auth;

import com.jeje.policycompass.domain.auth.dto.*;
import com.jeje.policycompass.domain.member.MemberService;
import com.jeje.policycompass.domain.member.dto.MemberResponse;
import com.jeje.policycompass.global.response.ApiResponseForm;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final MemberService memberService;

    @Operation(summary = "회원등록. presigned URL 발급 및 업로드가 선행되어야 함. - JWT 필요")
    @PostMapping("api/auth/register")
    public ResponseEntity<ApiResponseForm<CreateMemberResponse>> signup(@RequestBody MemberRequest requestDto) {
        CreateMemberResponse createMemberResponse = authService.signup(requestDto);
        return ResponseEntity.ok(ApiResponseForm.created(createMemberResponse, "회원가입 성공"));
    }

    @Operation(summary = "해당 JWT 토큰의 유저정보 등록여부. - JWT 필요")
    @PostMapping("api/auth/isinit")
    public ResponseEntity<ApiResponseForm<Boolean>> isInit() {
        UUID memberId = authService.getMemberIdFromToken();
        Boolean isInit = memberService.existsById(memberId);
        return ResponseEntity.ok(ApiResponseForm.success(isInit, "회원 등록 확인 결과:" + isInit.toString()));
    }

    @Operation(summary = "회원 정보 수정")
    @PutMapping("api/auth")
    public ResponseEntity<ApiResponseForm<MemberResponse>> updateMemberInfo(
            @RequestBody UpdateMemberRequest requestDto) {
        UUID memberId = authService.getMemberIdFromToken();
        MemberResponse memberResponse = authService.updateMember(memberId, requestDto);
        return ResponseEntity.ok(ApiResponseForm.success(memberResponse, "회원 정보 수정 성공"));
    }

    @Operation(summary = "회원탈퇴(유저 정보 삭제)")
    @DeleteMapping("api/auth")
    public ResponseEntity<ApiResponseForm<Void>> deleteMember() {
        UUID memberId = authService.getMemberIdFromToken();
        authService.deleteMember(memberId);
        return ResponseEntity.ok(ApiResponseForm.success(null, "회원 탈퇴 성공"));
    }

    @Operation(summary = "이메일 중복 체크 - JWT 필요 X")
    @GetMapping("api/auth/check-email")
    public ResponseEntity<ApiResponseForm<CheckEmailResponse>> checkEmailDuplication(@RequestParam String email) {
        CheckEmailResponse checkEmailResponse = authService.validateDuplicateEmail(email);
        return ResponseEntity.ok(ApiResponseForm.success(checkEmailResponse, "이메일 중복 확인 성공"));
    }

    @Operation(summary = "닉네임 중복 체크 - JWT 필요 X")
    @GetMapping("api/auth/check-nickname")
    public ResponseEntity<ApiResponseForm<CheckNicknameResponse>> checkNicknameDuplication(@RequestParam String nickname) {
        CheckNicknameResponse checkNicknameResponse = authService.validateDuplicateNickName(nickname);
        return ResponseEntity.ok(ApiResponseForm.success(checkNicknameResponse, "닉네임 중복 확인 성공"));
    }
}
