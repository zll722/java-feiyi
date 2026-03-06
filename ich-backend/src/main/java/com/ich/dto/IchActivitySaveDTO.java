package com.ich.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动发布/修改 DTO
 */
@Data
public class IchActivitySaveDTO {

    /** 修改时传入，新增时留空 */
    private Long id;

    @NotBlank(message = "活动标题不能为空")
    private String title;

    /** 活动类型：EXHIBITION / WORKSHOP / TRAINING / OTHER */
    private String type;

    private Long projectId;

    private String description;
    private String coverImage;

    @NotNull(message = "活动开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @NotNull(message = "活动结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private String location;
    private String regionCode;

    /** 最大报名人数（null 表示不限） */
    private Integer maxCapacity;
}
