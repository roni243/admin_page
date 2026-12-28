package com.example.admin_page.domain.place_tag_plan.plan;

import com.example.admin_page.domain.groups.Group;
import com.example.admin_page.domain.members.domain.Member;
import com.example.admin_page.domain.place_tag_plan.plan_tag.PlanTag;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plan_tb")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_member_id", nullable = false)
    private Member creatorMember;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id") // nullable = false 제거
    private Group group;

    @Column(name = "title", nullable = false)
    private String title;

    // 태그 목록 - 중간 테이블(PlanTag)을 통해 N:N 관계 설정
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<PlanTag> planTags = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "plan_datetime", nullable = false)
    private LocalDateTime planDatetime;

    @Builder
    public Plan(Member creatorMember, Group group, String title, LocalDateTime planDatetime) {
        this.creatorMember = creatorMember;
        this.group = group;
        this.title = title;
        this.planDatetime = planDatetime;
    }

}