package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 轮播图配置实体（对应 sys_banner 表）
 */
@Data
@TableName("sys_banner")
public class SysBanner {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 轮播图标题/描述 */
    private String title;

    /** 轮播图片 URL */
    private String imageUrl;

    /** 点击跳转链接（可选） */
    private String linkUrl;

    /** 关联目标类型（如 PROJECT） */
    private String targetType;

    /** 关联目标ID */
    private Long targetId;

    /** 排序权重 */
    private Integer sortOrder;

    /** 状态：1=启用，0=停用 */
    private Integer status;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
