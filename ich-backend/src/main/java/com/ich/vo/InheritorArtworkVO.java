package com.ich.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InheritorArtworkVO {
    private Long id;
    private Long inheritorId;
    private String inheritorName;
    private Long projectId;
    private String projectName;
    private String title;
    private String description;
    private String images;
    private Integer createYear;
    private Integer viewCount;
    private LocalDateTime createTime;
}
