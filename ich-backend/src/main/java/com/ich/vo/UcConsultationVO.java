package com.ich.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UcConsultationVO {
    private Long id;
    private Long userId;
    private String username;
    private String userAvatar;
    private Long inheritorId;
    private String inheritorName;
    private Long projectId;
    private String question;
    private String answer;
    private LocalDateTime answerTime;
    private String status;
    private LocalDateTime createTime;
}
