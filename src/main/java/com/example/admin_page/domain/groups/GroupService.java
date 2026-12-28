package com.example.admin_page.domain.groups;

import com.example.admin_page.common.exception.Exception404;
//import com.example.admin_page.common.paging.PageResponseDTO;
import com.example.admin_page.domain.chats.ChatRepository;
//import com.example.admin_page.domain.groups.dto.GroupListResponse;
//import com.example.admin_page.domain.groups.dto.GroupMemberResponse;
//import com.example.admin_page.domain.groups.dto.GroupMembersAddRequest;
//import com.example.admin_page.domain.groups.event.CreateGroupEvent;
import com.example.admin_page.domain.members.domain.Member;
import com.example.admin_page.domain.members.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(value = "h2TransactionManager", readOnly = true)
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final MemberRepository memberRepository;
    private final ChatRepository chatRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Group createGroup(
            GroupCreateRequest request,
            String creatorEmail
    ) {
        Member creator = memberRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new Exception404("사용자를 찾을 수 없습니다."));

        // 1. DTO로부터 Group 엔티티 생성 및 저장
        Group newGroup = Group.from(request);
        groupRepository.save(newGroup);

        // 2. 생성자를 OWNER로 하는 그룹 멤버 생성 및 저장
        GroupMember ownerMember = GroupMember.of(
                newGroup,
                creator
        );
        groupMemberRepository.save(ownerMember);

        // 3.완료되면 변경사실 전파
        //eventPublisher.publishEvent(new CreateGroupEvent(newGroup, creator));
        return newGroup;
    }
}