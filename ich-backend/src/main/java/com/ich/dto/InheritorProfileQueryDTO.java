package com.ich.dto;

import lombok.Data;

/**
 * 传承人档案查询 DTO
 */
@Data
public class InheritorProfileQueryDTO {

    private String realName;
    private String regionCode;
    private String level;
    private String applyStatus;

    private long current = 1L;
    private long size    = 10L;
}
