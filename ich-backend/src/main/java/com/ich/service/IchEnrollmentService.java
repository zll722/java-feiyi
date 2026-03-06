package com.ich.service;

import com.ich.common.PageResult;
import com.ich.dto.EnrollmentDTO;
import com.ich.vo.EnrollmentVO;

import java.util.List;

/**
 * 活动报名 Service
 */
public interface IchEnrollmentService {

    /** 用户报名（含过期/容量校验 + 并发防超卖） */
    Long enroll(EnrollmentDTO dto);

    /** 取消报名 */
    void cancel(Long enrollmentId);

    /** 管理员审核报名 */
    void audit(Long enrollmentId, String status);

    /** 签到（管理员/传承人操作） */
    void checkIn(Long enrollmentId);

    /** 查询某活动报名名单（管理员） */
    List<EnrollmentVO> listByActivity(Long activityId, String status);

    /** 查询当前用户的报名记录 */
    List<EnrollmentVO> listMine();

    /**
     * 导出活动报名名单为 Excel（占位符，后续接入 EasyExcel）
     *
     * @param activityId 活动ID
     * @return Excel 文件字节数组（当前返回空，后续实现）
     */
    byte[] exportEnrollmentExcel(Long activityId);
}
