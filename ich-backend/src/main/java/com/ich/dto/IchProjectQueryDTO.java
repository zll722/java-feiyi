package com.ich.dto;

import lombok.Data;

/**
 * 非遗项目分页查询 DTO
 */
@Data
public class IchProjectQueryDTO {

    /** 项目名称（模糊匹配） */
    private String name;

    /** 所属类别ID */
    private Long categoryId;

    /** 保护级别编码 */
    private String levelCode;

    /** 所属地区编码 */
    private String regionCode;

    /** 保护状态：GOOD/NORMAL/ENDANGERED */
    private String protectStatus;

    /** 审核状态（管理员使用：DRAFT/PENDING/APPROVED/REJECTED） */
    private String auditStatus;

    /** 当前页（默认 1） */
    private Long current = 1L;

    /** 每页条数（默认 10） */
    private Long size = 10L;
}
