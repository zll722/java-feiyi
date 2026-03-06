package com.ich.dto;

import lombok.Data;

@Data
public class UcConsultationQueryDTO {
    private Long inheritorId;
    private String status; // PENDING, ANSWERED, CLOSED
    private String question;
    private Integer current = 1;
    private Integer size = 10;
}
