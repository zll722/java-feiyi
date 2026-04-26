package com.ich.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ich.entity.IchProject;
import com.ich.vo.IchProjectDetailVO;
import com.ich.vo.IchProjectVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 非遗项目 Mapper
 */
@Mapper
public interface IchProjectMapper extends BaseMapper<IchProject> {

    /**
     * 带条件分页查询项目 VO（连表查 category/region/level 名称 + 标签）
     *
     * @param page         分页参数
     * @param name         名称关键字（可为null）
     * @param categoryId   类别ID（可为null）
     * @param levelCode    级别编码（可为null）
     * @param regionCode   地区编码（可为null）
     * @param protectStatus 保护状态（可为null）
     * @param auditStatus  审核状态（可为null，前台固定传 APPROVED）
     * @return 分页结果（VO）
     */
    Page<IchProjectVO> selectProjectPage(
            Page<IchProjectVO> page,
            @Param("name")          String name,
            @Param("categoryId")    Long   categoryId,
            @Param("levelCode")     String levelCode,
            @Param("regionCode")    String regionCode,
            @Param("protectStatus") String protectStatus,
            @Param("auditStatus")   String auditStatus
    );

    /**
     * 查询项目详情 VO（连表 + 关联传承人 + 工艺步骤）
     */
    IchProjectDetailVO selectProjectDetail(@Param("id") Long id);

    Integer countCollectionsByProjectId(@Param("projectId") Long projectId);

    Integer countCommentsByProjectId(@Param("projectId") Long projectId);

    BigDecimal calcAverageScoreByProjectId(@Param("projectId") Long projectId);

    int increaseViewCount(@Param("projectId") Long projectId);
}
