package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 非遗类别字典实体（对应 sys_category 表）
 */
@Data
@TableName("sys_category")
public class SysCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 类别名称（如：传统技艺、民俗、传统美术等） */
    private String name;

    /** 父类ID（NULL=顶级类别） */
    private Long parentId;

    private String  icon;
    private Integer sortOrder;
    private String  description;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
