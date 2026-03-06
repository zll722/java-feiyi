package com.ich.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 非遗项目列表 VO（脱敏后返回给前端）
 */
@Data
public class IchProjectVO {

    private Long   id;
    private String name;

    /** 类别名称（冗余展示） */
    private String categoryName;

    /** 级别名称 */
    private String levelName;

    /** 地区名称 */
    private String regionName;

    private String summary;
    private String coverImage;
    private String protectStatus;
    private String auditStatus;

    private Integer viewCount;
    private Integer collectCount;
    private Integer commentCount;
    private BigDecimal scoreAvg;

    private BigDecimal longitude;
    private BigDecimal latitude;

    /** 关联标签 */
    private List<String> tags;

    private LocalDateTime createTime;
}
