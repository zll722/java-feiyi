package com.ich.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ich_craft_step")
public class IchCraftStep {

    private Long id;
    private Long projectId;
    private Integer stepNo;
    private String title;
    private String content;
    private String imageUrl;

    @TableField(exist = false)
    private Integer deleted;
}
