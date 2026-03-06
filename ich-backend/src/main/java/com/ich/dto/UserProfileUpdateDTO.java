package com.ich.dto;

import lombok.Data;

@Data
public class UserProfileUpdateDTO {
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
}
