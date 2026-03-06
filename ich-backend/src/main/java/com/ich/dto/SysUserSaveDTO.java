package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SysUserSaveDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    private String password;
    
    @NotBlank(message = "角色不能为空")
    private String role;
    
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private Integer status;
}
