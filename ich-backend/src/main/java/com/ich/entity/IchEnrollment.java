package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动报名实体（对应 ich_enrollment 表）
 */
@Data
@TableName("ich_enrollment")
public class IchEnrollment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long activityId;
    private Long userId;

    private String realName;
    private String phone;
    private String remark;

    /** 报名状态：PENDING / APPROVED / REJECTED / CANCELLED */
    private String status;

    /** 是否签到：0=未签到，1=已签到 */
    private Integer checkedIn;

    private LocalDateTime checkInTime;

    /** 活动电子凭证（二维码内容/URL） */
    private String qrCode;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
