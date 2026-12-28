package com.example.admin_page.initializer;

import com.example.admin_page.domain.members.domain.Member;
import com.example.admin_page.domain.members.repository.MemberRepository;
import com.example.admin_page.domain.place_tag_plan.plan.Participant;
import com.example.admin_page.domain.place_tag_plan.plan.Plan;
import com.example.admin_page.domain.place_tag_plan.plan.PlanJpaRepository;

import com.example.admin_page.domain.place_tag_plan.plan.ParticipantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional
@Profile("local")
@Order(13)
public class DataInitializer13_Participant implements CommandLineRunner {

    private final ParticipantRepository participantRepository;
    private final PlanJpaRepository planRepository;
    private final MemberRepository memberRepository;

    private final Random random = new Random();

    @Override
    public void run(String... args) throws Exception {
        log.info("🧍 참가자(Participant) 더미 데이터 생성 시작");

        List<Plan> plans = planRepository.findAll();
        List<Member> members = memberRepository.findAll();

        if (plans.isEmpty() || members.isEmpty()) {
            log.warn("❌ Plan 또는 Member 데이터가 부족합니다. Participant 생성 중단");
            return;
        }

        int count = 0;
        for (Plan plan : plans) {
            // 각 Plan당 2~4명 랜덤 참가자 생성
            int participantCount = 2 + random.nextInt(3);
            for (int i = 0; i < participantCount; i++) {
                Member member = members.get(random.nextInt(members.size()));

                // 중복 방지: 같은 플랜에 같은 멤버가 이미 참가했는지 확인
                boolean exists = participantRepository.existsByPlanAndMember(plan, member);
                if (exists) continue;

                Participant participant = Participant.builder()
                        .plan(plan)
                        .member(member)
                        .build();

                participantRepository.save(participant);
                count++;
            }
        }

        log.info("✅ 참가자(Participant) 더미 데이터 생성 완료 (총 {}명)", count);
    }


}