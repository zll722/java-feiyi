package com.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("uc_collection")
public class UcCollection {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String targetType; // PROJECT, ARTWORK, INHERITOR

    private Long targetId;

    private LocalDateTime createTime;
}
