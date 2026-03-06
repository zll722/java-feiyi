package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UcConsultationSubmitDTO {

    @NotNull(message = "咨询的目标传承人 ID 不能为空")
    private Long inheritorId;

    @NotBlank(message = "咨询内容不能为空")
    private String question;
}
