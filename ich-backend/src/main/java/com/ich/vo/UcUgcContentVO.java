package com.ich.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UcUgcContentVO {
    private Long id;
    private Long userId;
    private String username;
    private String userAvatar;
    private Long projectId;
    private String projectName;
    private String type;
    private String content;
    private String images;
    private Integer status;
    private LocalDateTime createTime;
}
