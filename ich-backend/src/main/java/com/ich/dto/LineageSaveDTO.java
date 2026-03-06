package com.ich.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LineageSaveDTO {
    
    @NotNull(message = "师傅传承人档案ID不能为空")
    private Long masterId;

    @NotNull(message = "徒弟传承人档案ID不能为空")
    private Long apprenticeId;

    @NotNull(message = "关联非遗项目ID不能为空")
    private Long projectId;

    private Integer startYear;
    private Integer endYear;
    private String relationDesc;
}
