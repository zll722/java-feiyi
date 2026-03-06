package com.ich.dto;

import lombok.Data;

@Data
public class UcCollectionQueryDTO {
    private String targetType;
    private Integer current = 1;
    private Integer size = 10;
}
