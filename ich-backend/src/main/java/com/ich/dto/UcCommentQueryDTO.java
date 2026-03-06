package com.ich.dto;

import lombok.Data;

@Data
public class UcCommentQueryDTO {
    private String targetType;
    private Long targetId;
    private String content;
    private Integer status;
    private Integer current = 1;
    private Integer size = 10;
}
