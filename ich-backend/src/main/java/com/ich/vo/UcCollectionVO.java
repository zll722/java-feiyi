package com.ich.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UcCollectionVO {
    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    private LocalDateTime createTime;

    // Additional info depending on targetType
    private String targetName; 
    private String targetCover;
    private String targetDesc;
}
