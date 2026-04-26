package com.ich.dto;

import lombok.Data;

@Data
public class UcUgcSubmitDTO {
    private Long projectId;
    private String type;
    private String content;
    private String images;
}
