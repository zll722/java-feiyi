package com.ich.vo;

import lombok.Data;
import java.util.List;

/**
 * 传承谱系图谱节点 VO（用于树状数据渲染）
 */
@Data
public class LineageTreeVO {

    /** 关联传承人档案ID */
    private Long id;
    
    /** 传承人姓名 */
    private String name;
    
    /** 头像 */
    private String avatar;
    
    /** 级别：NATIONAL, PROVINCIAL 等 */
    private String level;
    
    /** 技艺特长 */
    private String specialty;
    
    /** 所属地区 */
    private String regionName;
    
    /** 作为徒弟时的关联关系记录（如果是根节点或者没有师傅则为空） */
    private RelationInfo relationInfo;

    /** 徒弟列表（子节点） */
    private List<LineageTreeVO> children;
    
    @Data
    public static class RelationInfo {
        private Long   lineageId;
        private Long   projectId;
        private Integer startYear;
        private Integer endYear;
        private String relationDesc;
    }
}
