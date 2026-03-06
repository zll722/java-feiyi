package com.ich.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UcCommentVO {
    private Long id;
    private String targetType;
    private Long targetId;
    private Long userId;
    private String username;
    private String userAvatar;
    private Long parentId;
    private String content;
    private Integer score;
    private Integer status;
    private LocalDateTime createTime;
}
