package com.ich.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动报名记录 VO（管理员名单 / 用户自查）
 */
@Data
public class EnrollmentVO {

    private Long   id;
    private Long   activityId;
    private String activityTitle;

    private Long   userId;
    private String realName;
    private String phone;
    private String remark;

    /** 报名状态：PENDING / APPROVED / REJECTED / CANCELLED */
    private String status;

    /** 是否签到 */
    private Integer checkedIn;
    private LocalDateTime checkInTime;

    /** 电子凭证 */
    private String qrCode;

    private LocalDateTime createTime;
}
