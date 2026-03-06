package com.ich.dto;

import lombok.Data;

@Data
public class InheritorPostQueryDTO {
    private Long inheritorId;
    private String content;
    private Integer current = 1;
    private Integer size = 10;
}
