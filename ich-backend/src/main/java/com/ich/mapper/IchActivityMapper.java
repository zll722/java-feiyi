package com.ich.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ich.entity.IchActivity;
import com.ich.vo.IchActivityVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 活动 Mapper
 */
@Mapper
public interface IchActivityMapper extends BaseMapper<IchActivity> {

    /**
     * 分页查询活动 VO（连表地区/项目名称）
     */
    Page<IchActivityVO> selectActivityPage(
            Page<IchActivityVO> page,
            @Param("title")       String title,
            @Param("type")        String type,
            @Param("status")      String status,
            @Param("regionCode")  String regionCode,
            @Param("projectId")   Long   projectId
    );

    /**
     * 防超卖：用数据库原子自增（仅当 enrolled_count < max_capacity 或 max_capacity 为 NULL 时成功）
     * 返回受影响行数（1=成功，0=已满）
     */
    int incrementEnrolledCount(@Param("activityId") Long activityId);

    /**
     * 报名取消时回滚计数
     */
    int decrementEnrolledCount(@Param("activityId") Long activityId);
}
