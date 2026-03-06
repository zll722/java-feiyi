package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 在线咨询/问答实体（对应 uc_consultation 表）
 */
@Data
@TableName("uc_consultation")
public class UcConsultation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 提问用户 sys_user.id */
    private Long userId;

    /** 被咨询的传承人档案ID */
    private Long inheritorId;

    /** 关联的非遗项目ID（可选） */
    private Long projectId;

    /** 咨询问题内容 */
    private String question;

    /** 传承人回复内容（NULL=未回复） */
    private String answer;

    /** 回复时间 */
    private LocalDateTime answerTime;

    /** 问答状态：PENDING, ANSWERED, CLOSED */
    private String status;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
