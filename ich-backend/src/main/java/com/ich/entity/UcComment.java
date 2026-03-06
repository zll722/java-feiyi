package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 统一评论实体（对应 uc_comment 表）
 */
@Data
@TableName("uc_comment")
public class UcComment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 评论目标类型：PROJECT, ARTWORK, POST, LOG */
    private String targetType;

    /** 评论目标ID */
    private Long targetId;

    /** 评论者 sys_user.id */
    private Long userId;

    /** 父评论ID（NULL=顶级评论，非NULL=回复） */
    private Long parentId;

    /** 评论内容 */
    private String content;

    /** 评分（1-5星，仅 PROJECT 类型有效） */
    private Integer score;

    /** 状态：1=正常，0=已屏蔽 */
    private Integer status;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
