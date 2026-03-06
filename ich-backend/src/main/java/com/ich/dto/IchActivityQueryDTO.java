package com.ich.dto;

import lombok.Data;

/**
 * 活动分页查询 DTO
 */
@Data
public class IchActivityQueryDTO {

    private String title;
    private String type;
    private String status;
    private String regionCode;
    private Long   projectId;

    private Long current = 1L;
    private Long size    = 10L;
}
