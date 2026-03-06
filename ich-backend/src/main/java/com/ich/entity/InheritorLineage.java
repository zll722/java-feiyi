package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 传承谱系师徒关系实体（对应 inheritor_lineage 表）
 */
@Data
@TableName("inheritor_lineage")
public class InheritorLineage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 师傅的传承人档案ID */
    private Long masterId;

    /** 徒弟的传承人档案ID */
    private Long apprenticeId;

    /** 关联的非遗项目ID（同一师傅可在不同项目收不同徒弟） */
    private Long projectId;

    private Integer startYear;
    private Integer endYear;
    private String  relationDesc;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
