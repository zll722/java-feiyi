package com.ich.dto;

import lombok.Data;

@Data
public class IchClueQueryDTO {
    private String name;
    private String regionCode;
    private String status; // PENDING, APPROVED, REJECTED
    private Integer current = 1;
    private Integer size = 10;
}
