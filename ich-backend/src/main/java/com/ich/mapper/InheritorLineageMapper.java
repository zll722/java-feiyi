package com.ich.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ich.entity.InheritorLineage;
import com.ich.vo.LineageTreeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 传承谱系师徒关系 Mapper
 */
@Mapper
public interface InheritorLineageMapper extends BaseMapper<InheritorLineage> {

    /**
     * 查询某非遗项目下的所有师徒关系（扁平列表，供 Service 层构建树）
     *
     * @param projectId 非遗项目ID
     * @return 携带传承人基础信息的关系列表
     */
    List<LineageRelationDO> selectRelationsByProjectId(@Param("projectId") Long projectId);

    /**
     * 查询某传承人作为师傅的所有徒弟关系（跨项目）
     */
    List<LineageRelationDO> selectApprenticesByMasterId(@Param("masterId") Long masterId);

    /**
     * 内部数据对象：师徒关系平铺行（连表传承人基础信息）
     */
    @lombok.Data
    class LineageRelationDO {
        // --- 关系字段 ---
        private Long    lineageId;
        private Long    masterId;
        private Long    apprenticeId;
        private Long    projectId;
        private Integer startYear;
        private Integer endYear;
        private String  relationDesc;

        // --- 师傅基础信息 ---
        private String masterName;
        private String masterAvatar;
        private String masterLevel;
        private String masterSpecialty;
        private String masterRegionName;

        // --- 徒弟基础信息 ---
        private String apprenticeName;
        private String apprenticeAvatar;
        private String apprenticeLevel;
        private String apprenticeSpecialty;
        private String apprenticeRegionName;
    }
}
