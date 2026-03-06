package com.ich.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ich.entity.IchEnrollment;
import com.ich.vo.EnrollmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 活动报名 Mapper
 */
@Mapper
public interface IchEnrollmentMapper extends BaseMapper<IchEnrollment> {

    /**
     * 查询某活动的报名名单（含用户昵称，供管理员查看）
     */
    List<EnrollmentVO> selectEnrollmentList(
            @Param("activityId") Long   activityId,
            @Param("status")     String status
    );

    /**
     * 查询当前用户的报名记录列表（含活动标题）
     */
    List<EnrollmentVO> selectMyEnrollments(@Param("userId") Long userId);
}
