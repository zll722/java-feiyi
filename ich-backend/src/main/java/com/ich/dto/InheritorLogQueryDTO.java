package com.ich.dto;

import lombok.Data;

@Data
public class InheritorLogQueryDTO {
    private Long inheritorId;
    private Long projectId;
    private String title;
    private Integer status;
    private Integer current = 1;
    private Integer size = 10;
}
