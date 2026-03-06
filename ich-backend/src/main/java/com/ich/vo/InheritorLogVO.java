package com.ich.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InheritorLogVO {
    private Long id;
    private Long inheritorId;
    private String inheritorName;
    private Long projectId;
    private String projectName;
    private String title;
    private String content;
    private String images;
    private Integer status;
    private LocalDateTime createTime;
}
