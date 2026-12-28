package com.example.admin_page.domain.members.service;

import com.example.admin_page.common.exception.Exception401;
import com.example.admin_page.common.exception.Exception404;

import java.time.LocalDateTime;


import com.example.admin_page.domain.members.domain.Role;
import com.example.admin_page.domain.members.domain.Status;
import com.example.admin_page.domain.members.dto.MemberCreateDto;
import com.example.admin_page.domain.members.dto.MemberLoginDto;
import com.example.admin_page.domain.members.repository.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.admin_page.common.JwtTokenProvider;
import com.example.admin_page.common.exception.Exception400;
import com.example.admin_page.common.exception.Exception409;

import com.example.admin_page.domain.members.domain.Member;
//import com.example.admin_page.domain.members.SocialType;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional("h2TransactionManager")
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    private final String UPLOAD_DIR = "./uploads/profile/";
    private final String WEB_PATH_PREFIX = "/profile-images/";

    public Member create(MemberCreateDto memberCreateDto) {
        if (memberRepository.findByEmail(memberCreateDto.getEmail()).isPresent()) {
            throw new Exception409("이미 사용 중인 이메일입니다.");
        }

        Member member = Member.builder()
                .username(memberCreateDto.getUsername())
                .email(memberCreateDto.getEmail())
                .password(passwordEncoder.encode(memberCreateDto.getPassword()))
                .role(Role.USER)
                .status(Status.INACTIVE)
                .lastLogin(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        member.generateEmailVerificationToken();
        Member savedMember = memberRepository.save(member);


        return savedMember;
    }

    @Transactional(readOnly = true)
    public Member login(MemberLoginDto memberLoginDto) {
        Member member = memberRepository.findByEmail(memberLoginDto.getEmail())
                .orElseThrow(() -> new Exception401("이메일 또는 비밀번호가 일치하지 않습니다."));

        if (!passwordEncoder.matches(memberLoginDto.getPassword(), member.getPassword())) {
            throw new Exception401("이메일 또는 비밀번호가 일치하지 않습니다.");
        }

        postLogin(member);

        return member;
    }

    // 로그아웃
    public void logout(String token) {
        if (!jwtTokenProvider.validateToken(token)) {
            throw new Exception400("유효하지 않은 토큰입니다.");
        }

        long remainingExpiration = jwtTokenProvider.getRemainingExpiration(token);

    }


    public void postLogin(Member member) {
        if (member.getStatus() == Status.INACTIVE) {
            throw new Exception401("이메일 인증이 완료되지 않은 계정입니다. 이메일을 확인해주세요.");
        }
        if (member.getStatus() != Status.ACTIVE) {
            throw new Exception401("사용이 중지된 계정입니다.");
        }

        if (member.getLastLogin().isBefore(LocalDateTime.now().minusYears(1))) {
            member.setStatus(Status.INACTIVE);
            memberRepository.save(member);

            throw new Exception401("휴면계정입니다. 다시 로그인하여 활성화해주세요.");

        }

        member.setLastLogin(LocalDateTime.now());
        memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public boolean checkPassword(Long memberId, String password) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new Exception404("일치하는 회원이 없습니다."));
        return passwordEncoder.matches(password, member.getPassword());
    }

}