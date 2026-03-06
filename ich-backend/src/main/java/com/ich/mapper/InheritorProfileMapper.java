package com.ich.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ich.entity.InheritorProfile;
import com.ich.vo.InheritorProfileVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 传承人档案 Mapper
 */
@Mapper
public interface InheritorProfileMapper extends BaseMapper<InheritorProfile> {

    /**
     * 查询传承人档案 VO（连表 sys_user 获取头像/昵称，连表 sys_region 获取地区名）
     */
    InheritorProfileVO selectProfileVO(@Param("id") Long id);

    /**
     * 分页列表查询（连表 sys_user + sys_region）
     */
    List<InheritorProfileVO> selectProfileList(
            @Param("realName")    String realName,
            @Param("regionCode")  String regionCode,
            @Param("level")       String level,
            @Param("applyStatus") String applyStatus,
            @Param("offset")      long offset,
            @Param("limit")       long limit
    );

    /**
     * 统计总数（与 selectProfileList 条件一致）
     */
    long countProfileList(
            @Param("realName")    String realName,
            @Param("regionCode")  String regionCode,
            @Param("level")       String level,
            @Param("applyStatus") String applyStatus
    );
}
