package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SysBannerDTO {
    private String title;
    
    @NotBlank(message = "图片地址不能为空")
    private String imageUrl;
    
    private String linkUrl;
    private String targetType;
    private Long targetId;
    private Integer sortOrder;
    private Integer status;
}
