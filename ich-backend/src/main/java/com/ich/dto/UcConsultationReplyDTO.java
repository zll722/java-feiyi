package com.ich.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UcConsultationReplyDTO {
    @NotBlank(message = "回复内容不能为空")
    private String answer;
}
