package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UGC 用户共建内容实体（对应 uc_ugc_content 表）
 */
@Data
@TableName("uc_ugc_content")
public class UcUgcContent {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 上传用户 sys_user.id */
    private Long userId;

    /** 关联的非遗项目ID */
    private Long projectId;

    /** 内容类型：PHOTO=老照片，STORY=小故事 */
    private String type;

    /** 文字内容（故事/描述） */
    private String content;

    /** 图片 URL 列表（JSON 数组） */
    private String images;

    /** 状态：1=正常，0=隐藏/驳回 */
    private Integer status;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
