package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InheritorArtworkSaveDTO {
    
    private Long id;

    private Long projectId;

    @NotBlank(message = "作品名称不能为空")
    private String title;

    private String description;

    /** 作品图片 URL 列表（JSON 数组字符串） */
    private String images;

    private Integer createYear;
}
