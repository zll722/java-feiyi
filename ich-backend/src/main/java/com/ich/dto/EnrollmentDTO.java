package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 活动报名 DTO
 */
@Data
public class EnrollmentDTO {

    @NotNull(message = "活动ID不能为空")
    private Long activityId;

    @NotBlank(message = "报名姓名不能为空")
    private String realName;

    @NotBlank(message = "联系电话不能为空")
    private String phone;

    private String remark;
}
