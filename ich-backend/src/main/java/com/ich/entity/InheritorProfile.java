package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 传承人档案实体（对应 inheritor_profile 表）
 */
@Data
@TableName("inheritor_profile")
public class InheritorProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联 sys_user.id */
    private Long userId;

    private String  realName;
    private Integer gender;
    private LocalDate birthDate;
    private String  idCard;
    private String  regionCode;
    private String  address;

    /** 传承人级别：NATIONAL/PROVINCIAL/MUNICIPAL/COUNTY */
    private String level;

    private String specialty;
    private String bio;
    private String honor;
    private String certUrl;

    /** 入驻审核状态：PENDING/APPROVED/REJECTED */
    private String applyStatus;
    private String applyRemark;

    private Integer followerCount;
    private Integer viewCount;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
