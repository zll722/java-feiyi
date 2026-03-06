package com.ich.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InheritorPostVO {
    private Long id;
    private Long inheritorId;
    private String inheritorName;
    private String content;
    private String images;
    private Integer likeCount;
    private LocalDateTime createTime;
}
