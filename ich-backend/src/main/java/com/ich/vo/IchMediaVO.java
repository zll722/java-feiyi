package com.ich.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 多媒体资料 VO（脱敏，隐藏 deleted 等内部字段）
 */
@Data
public class IchMediaVO {

    private Long   id;
    private Long   projectId;
    private String projectName;   // 来自 ich_project（冗余展示）
    private Long   uploaderId;
    private String uploaderName;  // 来自 sys_user.nickname

    /** 资料类型：IMAGE / VIDEO / DOCUMENT */
    private String type;

    private String title;
    private String description;
    private String fileUrl;
    private String fileName;
    private Long   fileSize;
    private Integer duration;
    private String  coverUrl;

    /** 审核状态：PENDING / APPROVED / REJECTED */
    private String auditStatus;
    private String auditRemark;

    private Integer sortOrder;
    private LocalDateTime createTime;
}
