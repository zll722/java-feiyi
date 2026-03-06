package com.ich.dto;

import lombok.Data;

@Data
public class UcUgcContentQueryDTO {
    private Long projectId;
    private String type; // PHOTO, STORY
    private Integer status;
    private Integer current = 1;
    private Integer size = 10;
}
