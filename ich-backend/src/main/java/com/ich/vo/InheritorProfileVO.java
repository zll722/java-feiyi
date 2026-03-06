package com.ich.vo;

import lombok.Data;

import java.util.List;

/**
 * 传承人档案 VO（脱敏：隐藏 idCard、deleted 等敏感字段）
 */
@Data
public class InheritorProfileVO {

    private Long   id;
    private Long   userId;
    private String realName;
    private String nickname;         // 来自 sys_user
    private String avatar;           // 来自 sys_user
    private Integer gender;
    private String birthDate;
    private String regionCode;
    private String regionName;
    private String address;
    private String level;
    private String specialty;
    private String bio;
    private String honor;
    private String applyStatus;
    private Integer followerCount;
    private Integer viewCount;

    /** 关联的非遗项目列表 */
    private List<ProjectSimpleVO> projects;

    @Data
    public static class ProjectSimpleVO {
        private Long    projectId;
        private String  projectName;
        private String  coverImage;
        private Boolean isPrimary;
    }
}
