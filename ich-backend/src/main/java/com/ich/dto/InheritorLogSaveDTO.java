package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InheritorLogSaveDTO {

    private Long id;

    @NotBlank(message = "记录标题不能为空")
    private String title;

    private String content;

    private Long projectId;

    private String images;

    private Integer status; // 1=公开，0=私密
}
