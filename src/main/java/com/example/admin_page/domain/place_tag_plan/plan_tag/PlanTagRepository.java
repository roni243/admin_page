package com.example.admin_page.domain.place_tag_plan.plan_tag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface PlanTagRepository extends JpaRepository<PlanTag, Long> {
    List<PlanTag> findByPlanId(Long planId);


}