package com.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ich.common.ResultCode;
import com.ich.dto.EnrollmentDTO;
import com.ich.entity.IchActivity;
import com.ich.entity.IchEnrollment;
import com.ich.exception.BusinessException;
import com.ich.mapper.IchActivityMapper;
import com.ich.mapper.IchEnrollmentMapper;
import com.ich.security.UserContext;
import com.ich.service.IchEnrollmentService;
import com.ich.vo.EnrollmentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动报名 Service 实现
 *
 * <p><b>并发防超卖说明：</b>
 * <pre>
 * 方案：数据库原子 UPDATE + 事务
 *
 *   UPDATE ich_activity
 *   SET enrolled_count = enrolled_count + 1
 *   WHERE id = #{id}
 *     AND (max_capacity IS NULL OR enrolled_count < max_capacity)
 *
 * 利用 MySQL InnoDB 行锁，UPDATE 语句是原子的。
 * 受影响行数 = 0 时说明已满员，抛出业务异常，事务回滚。
 * 此方案在 QPS < 5000 的场景下足够可靠。
 *
 * 高并发场景升级方案（注释占位，无需现在实现）：
 *   1. Redis DECR 预减库存（原子性），通过则入队异步落库
 *   2. 分布式锁（Redisson）保护整个 enroll() 临界区
 *   3. 数据库乐观锁（version 字段 CAS）
 * </pre>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IchEnrollmentServiceImpl implements IchEnrollmentService {

    private final IchEnrollmentMapper enrollmentMapper;
    private final IchActivityMapper   activityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long enroll(EnrollmentDTO dto) {
        Long userId = UserContext.getUserId();

        // 1. 查询活动并校验状态
        IchActivity activity = activityMapper.selectById(dto.getActivityId());
        if (activity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "活动不存在");
        }
        if (!"PUBLISHED".equals(activity.getStatus())) {
            throw new BusinessException("该活动当前不接受报名");
        }

        // 2. 校验活动是否已过期（报名截止时间 = 活动开始时间）
        if (LocalDateTime.now().isAfter(activity.getStartTime())) {
            throw new BusinessException("活动已开始，报名已截止");
        }

        // 3. 校验是否已报名（防重复，并复用已取消的记录，避免 uk_activity_user 唯一索引冲突）
        IchEnrollment exist = enrollmentMapper.selectOne(new LambdaQueryWrapper<IchEnrollment>()
                .eq(IchEnrollment::getActivityId, dto.getActivityId())
                .eq(IchEnrollment::getUserId, userId)
        );

        if (exist != null) {
            if (!"CANCELLED".equals(exist.getStatus())) {
                throw new BusinessException("您已报名该活动，请勿重复报名");
            }
        }

        // 4. 防超卖核心逻辑：数据库原子 UPDATE（行锁保证并发安全）
        //    SQL: UPDATE ich_activity SET enrolled_count = enrolled_count + 1
        //         WHERE id = ? AND (max_capacity IS NULL OR enrolled_count < max_capacity)
        int affectedRows = activityMapper.incrementEnrolledCount(dto.getActivityId());
        if (affectedRows == 0) {
            // 受影响行数为 0 => 名额已满（或活动被并发修改，事务回滚）
            throw new BusinessException("活动名额已满，报名失败");
        }

        if (exist != null) {
            // 5a. 复用已取消记录
            exist.setRealName(dto.getRealName());
            exist.setPhone(dto.getPhone());
            exist.setRemark(dto.getRemark());
            exist.setStatus("APPROVED");   // 简化：直接审核通过
            exist.setCheckedIn(0);
            exist.setQrCode(java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase());
            enrollmentMapper.updateById(exist);

            log.info("用户恢复报名成功: userId={}, activityId={}, enrollmentId={}",
                    userId, dto.getActivityId(), exist.getId());
            return exist.getId();
        }

        // 5b. 插入全新报名记录
        IchEnrollment enrollment = new IchEnrollment();
        enrollment.setActivityId(dto.getActivityId());
        enrollment.setUserId(userId);
        enrollment.setRealName(dto.getRealName());
        enrollment.setPhone(dto.getPhone());
        enrollment.setRemark(dto.getRemark());
        enrollment.setStatus("APPROVED");   // 简化：直接审核通过
        enrollment.setCheckedIn(0);
        // 生成简易电子凭证（UUID，生产中可生成二维码图片 URL）
        enrollment.setQrCode(java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase());
        enrollmentMapper.insert(enrollment);

        log.info("用户报名成功: userId={}, activityId={}, enrollmentId={}",
                userId, dto.getActivityId(), enrollment.getId());
        return enrollment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long enrollmentId) {
        IchEnrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "报名记录不存在");
        }
        // 只允许取消自己的报名（管理员可取消任意）
        if (!"ADMIN".equals(UserContext.getRole())
                && !enrollment.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权取消他人报名");
        }
        if ("CANCELLED".equals(enrollment.getStatus())) {
            throw new BusinessException("该报名已取消");
        }

        // 活动已开始则不允许取消
        IchActivity activity = activityMapper.selectById(enrollment.getActivityId());
        if (activity != null && LocalDateTime.now().isAfter(activity.getStartTime())) {
            throw new BusinessException("活动已开始，无法取消报名");
        }

        // 更新状态
        IchEnrollment update = new IchEnrollment();
        update.setId(enrollmentId);
        update.setStatus("CANCELLED");
        enrollmentMapper.updateById(update);

        // 回滚活动计数
        activityMapper.decrementEnrolledCount(enrollment.getActivityId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long enrollmentId, String status) {
        IchEnrollment exist = enrollmentMapper.selectById(enrollmentId);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "报名记录不存在");
        }
        IchEnrollment update = new IchEnrollment();
        update.setId(enrollmentId);
        update.setStatus(status);
        enrollmentMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(Long enrollmentId) {
        IchEnrollment exist = enrollmentMapper.selectById(enrollmentId);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "报名记录不存在");
        }
        if (exist.getCheckedIn() == 1) {
            throw new BusinessException("该用户已签到");
        }
        if (!"APPROVED".equals(exist.getStatus())) {
            throw new BusinessException("报名状态异常，无法签到");
        }
        IchEnrollment update = new IchEnrollment();
        update.setId(enrollmentId);
        update.setCheckedIn(1);
        update.setCheckInTime(LocalDateTime.now());
        enrollmentMapper.updateById(update);

        // 更新活动签到计数
        IchActivity actUpdate = new IchActivity();
        actUpdate.setId(exist.getActivityId());
        // 利用 MyBatis-Plus SQL SET 通过 UpdateWrapper 处理原子递增
        activityMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<IchActivity>()
                        .eq(IchActivity::getId, exist.getActivityId())
                        .setSql("checked_count = checked_count + 1")
        );
    }

    @Override
    public List<EnrollmentVO> listByActivity(Long activityId, String status) {
        return enrollmentMapper.selectEnrollmentList(activityId, status);
    }

    @Override
    public List<EnrollmentVO> listMine() {
        return enrollmentMapper.selectMyEnrollments(UserContext.getUserId());
    }

    @Override
    public byte[] exportEnrollmentExcel(Long activityId) {
        /*
         * TODO：EasyExcel 导出占位符
         *
         * 实现步骤（待引入 EasyExcel 依赖后填充）：
         *   1. pom.xml 添加：
         *      <dependency>
         *        <groupId>com.alibaba</groupId>
         *        <artifactId>easyexcel</artifactId>
         *        <version>3.3.4</version>
         *      </dependency>
         *
         *   2. 创建 EnrollmentExcelVO（@ExcelProperty 注解标注列名）
         *
         *   3. 调用：
         *      List<EnrollmentVO> list = listByActivity(activityId, null);
         *      ByteArrayOutputStream out = new ByteArrayOutputStream();
         *      EasyExcel.write(out, EnrollmentExcelVO.class)
         *               .sheet("报名名单")
         *               .doWrite(convertList(list));
         *      return out.toByteArray();
         */
        log.warn("exportEnrollmentExcel: EasyExcel 尚未集成，返回空数组。activityId={}", activityId);
        return new byte[0];
    }
}
