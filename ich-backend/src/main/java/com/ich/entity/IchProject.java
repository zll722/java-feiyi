package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 非遗项目实体（对应 ich_project 表）
 */
@Data
@TableName("ich_project")
public class IchProject {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目名称 */
    private String name;

    /** 所属类别ID */
    private Long categoryId;

    /** 保护级别编码 */
    private String levelCode;

    /** 所属地区编码 */
    private String regionCode;

    /** 项目简介 */
    private String summary;

    /** 历史渊源（富文本） */
    private String history;

    /** 工艺流程（富文本） */
    private String craftProcess;

    /** 封面图 URL */
    private String coverImage;

    /** 保护状态：GOOD/NORMAL/ENDANGERED */
    private String protectStatus;

    /** 审核状态：DRAFT/PENDING/APPROVED/REJECTED */
    private String auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 提交者 user_id */
    private Long submitterId;

    /** 浏览量（冗余） */
    private Integer viewCount;

    /** 收藏数（冗余） */
    private Integer collectCount;

    /** 评论数（冗余） */
    private Integer commentCount;

    /** 平均评分（冗余） */
    private BigDecimal scoreAvg;

    /** 经度（文化地图） */
    private BigDecimal longitude;

    /** 纬度（文化地图） */
    private BigDecimal latitude;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
