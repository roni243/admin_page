package com.example.admin_page.domain.members.dto;

//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.Size;
import lombok.Data;

public class MemberRequest {

    @Data
    public static class Update{
        private String username;
        private String profileImageUrl;
        private String defaultAddress;
    }


}