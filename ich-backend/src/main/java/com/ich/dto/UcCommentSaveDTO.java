package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UcCommentSaveDTO {

    @NotBlank(message = "评论目标类型不能为空")
    private String targetType; // PROJECT, ARTWORK, POST, LOG

    @NotNull(message = "评论目标ID不能为空")
    private Long targetId;

    private Long parentId;

    @NotBlank(message = "评论内容不能为空")
    private String content;

    private Integer score; // 1-5 星级评分
}
