package com.ich.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 行政区划字典实体（对应 sys_region 表）
 */
@Data
@TableName("sys_region")
public class SysRegion {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 国标区划编码（如 370000 = 山东省，370100 = 济南市） */
    private String code;

    private String name;

    /** 父级区划编码（省级为 NULL） */
    private String parentCode;

    /** 层级：1=省，2=市，3=区/县 */
    private Integer level;

    private Integer sortOrder;

    /** 中心经度（用于非遗文化地图） */
    private BigDecimal longitude;

    /** 中心纬度 */
    private BigDecimal latitude;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
