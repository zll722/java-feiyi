package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 非遗项目新增/修改 DTO
 */
@Data
public class IchProjectSaveDTO {

    /** 修改时需要传入，新增时留空 */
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

    /** 保护状态：GOOD/NORMAL/ENDANGERED */
    private String protectStatus;

    private BigDecimal longitude;
    private BigDecimal latitude;

    /** 关联标签ID列表 */
    private List<Long> tagIds;
}
