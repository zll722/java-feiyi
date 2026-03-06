package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 非遗类别 DTO（新增/修改共用）
 */
@Data
public class SysCategoryDTO {

    @NotBlank(message = "类别名称不能为空")
    private String  name;

    /** 父类ID（null=顶级） */
    private Long    parentId;

    private String  icon;
    private Integer sortOrder;
    private String  description;
}
