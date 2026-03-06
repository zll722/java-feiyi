package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 非遗活动实体（对应 ich_activity 表）
 */
@Data
@TableName("ich_activity")
public class IchActivity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    /** 活动类型：EXHIBITION / WORKSHOP / TRAINING / OTHER */
    private String type;

    private Long projectId;

    /** 主办传承人ID（管理员发布时为NULL） */
    private Long organizerId;

    private String description;
    private String coverImage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private String regionCode;

    /** 活动最大人数（NULL=不限制） */
    private Integer maxCapacity;

    private Integer enrolledCount;
    private Integer checkedCount;

    /** 活动状态：DRAFT / PUBLISHED / CANCELLED / FINISHED */
    private String status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
