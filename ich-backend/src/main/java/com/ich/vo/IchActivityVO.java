package com.ich.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动列表/详情 VO
 */
@Data
public class IchActivityVO {

    private Long   id;
    private String title;
    private String type;

    private Long   projectId;
    private String projectName;

    private String description;
    private String coverImage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private String regionCode;
    private String regionName;

    private Integer maxCapacity;
    private Integer enrolledCount;
    private Integer checkedCount;

    /** 活动状态：DRAFT / PUBLISHED / CANCELLED / FINISHED */
    private String status;

    /** 剩余名额（-1 表示不限） */
    private Integer remainCapacity;

    private LocalDateTime createTime;
}
