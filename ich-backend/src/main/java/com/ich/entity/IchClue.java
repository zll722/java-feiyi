package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 非遗线索上报（对应 ich_clue 表）
 */
@Data
@TableName("ich_clue")
public class IchClue {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 上报用户 sys_user.id */
    private Long reporterId;

    /** 非遗线索名称 */
    private String name;

    /** 所属类别ID（可选） */
    private Long categoryId;

    /** 所属地区编码 */
    private String regionCode;

    /** 线索描述 */
    private String description;

    /** 线索图片 URL 列表（JSON 数组） */
    private String images;

    /** 上报人联系方式 */
    private String contactInfo;

    /** 审核状态 PENDING, APPROVED, REJECTED */
    private String status;

    /** 审核备注/驳回原因 */
    private String auditRemark;

    /** 审核管理员 sys_user.id */
    private Long auditorId;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
