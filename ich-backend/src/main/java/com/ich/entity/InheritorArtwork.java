package com.ich.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 传承人作品档案（对应 inheritor_artwork 表）
 */
@Data
@TableName("inheritor_artwork")
public class InheritorArtwork {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 传承人档案ID */
    private Long inheritorId;

    /** 关联非遗项目ID（可选） */
    private Long projectId;

    /** 作品名称 */
    private String title;

    /** 作品描述 */
    private String description;

    /** 作品图片 URL 列表（JSON 数组） */
    private String images;

    /** 创作年份 */
    private Integer createYear;

    /** 浏览量 */
    private Integer viewCount;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
