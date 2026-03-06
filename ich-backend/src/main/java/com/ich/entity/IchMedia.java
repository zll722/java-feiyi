package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 非遗多媒体资料实体（对应 ich_media 表）
 */
@Data
@TableName("ich_media")
public class IchMedia {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联非遗项目ID（可为NULL，表示传承人个人作品） */
    private Long projectId;

    /** 上传者 sys_user.id */
    private Long uploaderId;

    /** 资料类型：IMAGE / VIDEO / DOCUMENT */
    private String type;

    private String title;
    private String description;

    /** 文件存储 URL（可访问路径） */
    private String fileUrl;

    /** 原始文件名 */
    private String fileName;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 视频/音频时长（秒） */
    private Integer duration;

    /** 视频封面图 URL */
    private String coverUrl;

    /** 审核状态：PENDING / APPROVED / REJECTED */
    private String auditStatus;

    private String auditRemark;

    private Integer sortOrder;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
