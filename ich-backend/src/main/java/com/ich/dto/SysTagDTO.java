package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SysTagDTO {
    @NotBlank(message = "标签名称不能为空")
    private String name;
    
    private String color;
    private Integer sortOrder;
}

