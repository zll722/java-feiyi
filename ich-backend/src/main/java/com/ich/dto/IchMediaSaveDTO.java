package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 多媒体资料元数据保存 DTO（文件上传后补充标题/描述等信息）
 */
@Data
public class IchMediaSaveDTO {

    /** 修改时传入，新增时留空 */
    private Long id;

    /** 关联非遗项目ID（可选） */
    private Long projectId;

    /** 资料类型：IMAGE / VIDEO / DOCUMENT */
    @NotBlank(message = "资料类型不能为空")
    private String type;

    private String title;
    private String description;

    /** 文件存储 URL（上传接口返回后填入） */
    @NotBlank(message = "文件 URL 不能为空")
    private String fileUrl;

    private String fileName;
    private Long   fileSize;
    private Integer duration;
    private String  coverUrl;
    private Integer sortOrder;
}
