package com.ich.dto;

import lombok.Data;

@Data
public class SysUserQueryDTO {
    private String username;
    private String phone;
    private String role;
    private Integer status;

    private Integer current = 1;
    private Integer size = 10;
}
