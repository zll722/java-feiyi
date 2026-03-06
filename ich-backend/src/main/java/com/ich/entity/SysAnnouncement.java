package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统公告实体（对应 sys_announcement 表）
 */
@Data
@TableName("sys_announcement")
public class SysAnnouncement {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 公告标题 */
    private String title;

    /** 公告内容（富文本） */
    private String content;

    /** 目标受众角色：ALL, ADMIN, INHERITOR, USER */
    private String targetRole;

    /** 发布者 sys_user.id */
    private Long publisherId;

    /** 是否置顶：1=是，0=否 */
    private Integer isTop;

    /** 状态：1=发布，0=草稿 */
    private Integer status;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
