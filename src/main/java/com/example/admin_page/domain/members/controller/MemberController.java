package com.example.admin_page.domain.members.controller;

import com.example.admin_page.common.CommonResponse;
import com.example.admin_page.common.JwtTokenProvider;

import com.example.admin_page.domain.members.dto.MemberCreateDto;
import com.example.admin_page.domain.members.dto.MemberLoginDto;
import com.example.admin_page.domain.members.dto.MemberResponse;
import com.example.admin_page.domain.members.domain.Member;
import com.example.admin_page.domain.members.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
//@SecurityRequirement(name = "Bearer Authentication")
public class MemberController {
    private final MemberService memberService;
    private final JwtTokenProvider jwtTokenProvider;


    @PostMapping("/create")
    public ResponseEntity<CommonResponse<?>> memberCreate(@RequestBody MemberCreateDto memberCreateDto) {
        Member member = memberService.create(memberCreateDto);
        return new ResponseEntity<>(CommonResponse.success(member.getId(), "회원가입 성공. 이메일 인증을 완료해주세요."), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<CommonResponse<?>> login(@RequestBody MemberLoginDto memberLoginDto) {
        Member member = memberService.login(memberLoginDto);
        String jwtToken = jwtTokenProvider.createToken(member.getEmail(), member.getRole(), member.getId());
        MemberResponse.Login loginInfo = new MemberResponse.Login(jwtToken, member);
        return new ResponseEntity<>(CommonResponse.success(loginInfo, "로그인 성공"), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<CommonResponse<?>> logout(HttpServletRequest request) {
        String token = jwtTokenProvider.resolveToken(request);
        memberService.logout(token);
        return ResponseEntity.ok(CommonResponse.success(null, "로그아웃 성공"));
    }
}