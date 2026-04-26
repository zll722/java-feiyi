package com.ich.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PortalInheritorLogVO {
    private Long id;
    private Long projectId;
    private String projectName;
    private String title;
    private String content;
    private String images;
    private LocalDateTime createTime;
}
