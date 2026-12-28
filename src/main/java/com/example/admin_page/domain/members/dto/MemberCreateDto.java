package com.example.admin_page.domain.members.dto;

//import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberCreateDto {
    private String username;

    private String email;

    private String password;

    private Set<Long> agreedTermIds;
}