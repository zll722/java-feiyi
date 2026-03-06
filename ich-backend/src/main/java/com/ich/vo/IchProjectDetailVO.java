package com.ich.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 非遗项目详情 VO（含富文本字段与关联传承人列表）
 */
@Data
public class IchProjectDetailVO {

    private Long   id;
    private String name;

    private Long   categoryId;
    private String categoryName;
    private String levelCode;
    private String levelName;
    private String regionCode;
    private String regionName;

    private String summary;
    private String history;
    private String craftProcess;
    private String coverImage;
    private String protectStatus;
    private String auditStatus;

    private Integer    viewCount;
    private Integer    collectCount;
    private Integer    commentCount;
    private BigDecimal scoreAvg;

    private BigDecimal longitude;
    private BigDecimal latitude;

    /** 关联标签名称列表 */
    private List<String> tags;

    /** 关联传承人列表（简略信息） */
    private List<InheritorSimpleVO> inheritors;

    /** 工艺步骤列表 */
    private List<CraftStepVO> craftSteps;

    /** 数字资产（图片/视频等）列表 */
    private List<IchMediaVO> mediaList;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @Data
    public static class InheritorSimpleVO {
        private Long   inheritorId;
        private String realName;
        private String avatar;
        private String level;
        private Boolean isPrimary;
    }

    @Data
    public static class CraftStepVO {
        private Integer stepNo;
        private String  title;
        private String  content;
        private String  imageUrl;
    }
}
