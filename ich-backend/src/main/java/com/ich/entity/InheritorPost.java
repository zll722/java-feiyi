package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 传承人动态记录（对应 inheritor_post 表）
 */
@Data
@TableName("inheritor_post")
public class InheritorPost {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 传承人档案ID */
    private Long inheritorId;

    /** 动态文字内容 */
    private String content;

    /** 动态图片 URL 列表（JSON 数组） */
    private String images;

    /** 点赞数 */
    private Integer likeCount;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
