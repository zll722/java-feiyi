package com.ich.dto;

import lombok.Data;

/**
 * 多媒体资料分页查询 DTO
 */
@Data
public class IchMediaQueryDTO {

    /** 关联项目ID（可选） */
    private Long projectId;

    /** 上传者ID（可选） */
    private Long uploaderId;

    /** 资料类型：IMAGE / VIDEO / DOCUMENT */
    private String type;

    /** 审核状态：PENDING / APPROVED / REJECTED */
    private String auditStatus;

    /** 标题关键字（模糊） */
    private String title;

    private Long current = 1L;
    private Long size    = 10L;
}
