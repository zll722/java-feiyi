package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class IchProjectSaveDTO {

    private Long id;

    @NotBlank(message = "项目名称不能为空")
    @Size(max = 128, message = "项目名称不超过128个字符")
    private String name;

    @NotBlank(message = "所属类别不能为空")
    private String categoryId;

    @NotBlank(message = "保护级别不能为空")
    private String levelCode;

    @NotBlank(message = "所属地区不能为空")
    private String regionCode;

    @Size(max = 512, message = "项目简介不超过512个字符")
    private String summary;

    private String history;

    private String craftProcess;

    private String coverImage;

    private String protectStatus;

    private BigDecimal longitude;
    private BigDecimal latitude;

    private List<Long> tagIds;

    private List<CraftStepDTO> craftSteps;

    @Data
    public static class CraftStepDTO {
        private Integer stepNo;
        private String title;
        private String content;
        private String imageUrl;
    }
}
