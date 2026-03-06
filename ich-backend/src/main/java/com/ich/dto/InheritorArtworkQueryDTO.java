package com.ich.dto;

import lombok.Data;

@Data
public class InheritorArtworkQueryDTO {
    private Long inheritorId;
    private Long projectId;
    private String title;
    private Integer current = 1;
    private Integer size = 10;
}
