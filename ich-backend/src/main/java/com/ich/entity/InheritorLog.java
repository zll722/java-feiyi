package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 传承日志记录（对应 inheritor_log 表）
 */
@Data
@TableName("inheritor_log")
public class InheritorLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 传承人档案ID */
    private Long inheritorId;

    /** 记录标题 */
    private String title;

    /** 记录内容 */
    private String content;

    /** 关联非遗项目ID（可选） */
    private Long projectId;

    /** 记录图片 URL 列表（JSON 数组） */
    private String images;

    /** 状态：1=公开，0=私密 */
    private Integer status;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
