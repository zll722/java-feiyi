package com.ich.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ich.entity.IchMedia;
import com.ich.vo.IchMediaVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 多媒体资料 Mapper
 */
@Mapper
public interface IchMediaMapper extends BaseMapper<IchMedia> {

    /**
     * 分页查询资料 VO（连表 ich_project / sys_user 获取名称）
     */
    Page<IchMediaVO> selectMediaPage(
            Page<IchMediaVO> page,
            @Param("projectId")  Long   projectId,
            @Param("uploaderId") Long   uploaderId,
            @Param("type")       String type,
            @Param("auditStatus") String auditStatus,
            @Param("title")      String title
    );
}
