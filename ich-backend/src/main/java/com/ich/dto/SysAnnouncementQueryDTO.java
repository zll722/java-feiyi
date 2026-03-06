package com.ich.dto;

import lombok.Data;

@Data
public class SysAnnouncementQueryDTO {
    private String title;
    private String targetRole;
    private Integer status;
    private Integer current = 1;
    private Integer size = 10;
}
