package com.ich.dto;

import lombok.Data;

/**
 * 项目审核 DTO
 */
@Data
public class AuditDTO {

    /** 审核状态：APPROVED / REJECTED */
    private String auditStatus;

    /** 审核备注（驳回时必填） */
    private String remark;
}
