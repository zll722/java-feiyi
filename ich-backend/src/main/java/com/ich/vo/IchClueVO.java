package com.ich.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class IchClueVO {
    private Long id;
    private Long reporterId;
    private String reporterName;
    private String name;
    private Long categoryId;
    private String regionCode;
    private String description;
    private String images;
    private String contactInfo;
    private String status;
    private String auditRemark;
    private LocalDateTime auditTime;
    private LocalDateTime createTime;
}
