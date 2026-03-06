package com.ich.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ich.common.PageResult;
import com.ich.common.ResultCode;
import com.ich.dto.IchActivityQueryDTO;
import com.ich.dto.IchActivitySaveDTO;
import com.ich.entity.IchActivity;
import com.ich.exception.BusinessException;
import com.ich.mapper.IchActivityMapper;
import com.ich.service.IchActivityService;
import com.ich.vo.IchActivityVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 活动 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IchActivityServiceImpl implements IchActivityService {

    private final IchActivityMapper activityMapper;

    @Override
    public PageResult<IchActivityVO> pageQuery(IchActivityQueryDTO dto, boolean isPortal) {
        String status = isPortal ? "PUBLISHED" : dto.getStatus();
        Page<IchActivityVO> page   = new Page<>(dto.getCurrent(), dto.getSize());
        Page<IchActivityVO> result = activityMapper.selectActivityPage(
                page, dto.getTitle(), dto.getType(), status,
                dto.getRegionCode(), dto.getProjectId()
        );
        // 计算剩余名额
        result.getRecords().forEach(this::fillRemainCapacity);
        return PageResult.of(result);
    }

    @Override
    public IchActivityVO getDetail(Long id) {
        IchActivity entity = activityMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "活动不存在");
        }
        // 简单 entity→VO 转换（详情可用独立 XML 连表，这里做基础映射）
        IchActivityVO vo = entityToVO(entity);
        fillRemainCapacity(vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(IchActivitySaveDTO dto) {
        validateTime(dto);
        IchActivity activity = buildEntity(dto);
        activity.setStatus("PUBLISHED");
        activity.setEnrolledCount(0);
        activity.setCheckedCount(0);
        activityMapper.insert(activity);
        log.info("活动发布成功: id={}, title={}", activity.getId(), activity.getTitle());
        return activity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(IchActivitySaveDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("活动ID不能为空");
        }
        IchActivity exist = activityMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "活动不存在");
        }
        if ("CANCELLED".equals(exist.getStatus()) || "FINISHED".equals(exist.getStatus())) {
            throw new BusinessException("已结束或已取消的活动不可修改");
        }
        validateTime(dto);
        IchActivity activity = buildEntity(dto);
        activity.setId(dto.getId());
        activityMapper.updateById(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        updateStatus(id, "CANCELLED");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(Long id) {
        updateStatus(id, "FINISHED");
    }

    // ---- 私有工具方法 ----

    private void updateStatus(Long id, String status) {
        IchActivity exist = activityMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "活动不存在");
        }
        IchActivity update = new IchActivity();
        update.setId(id);
        update.setStatus(status);
        activityMapper.updateById(update);
    }

    private void validateTime(IchActivitySaveDTO dto) {
        if (dto.getEndTime().isBefore(dto.getStartTime())) {
            throw new BusinessException("活动结束时间不能早于开始时间");
        }
        if (dto.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("活动开始时间不能早于当前时间");
        }
    }

    private void fillRemainCapacity(IchActivityVO vo) {
        if (vo.getMaxCapacity() == null) {
            vo.setRemainCapacity(-1);   // -1 表示不限名额
        } else {
            int enrolled = vo.getEnrolledCount() != null ? vo.getEnrolledCount() : 0;
            vo.setRemainCapacity(vo.getMaxCapacity() - enrolled);
        }
    }

    private IchActivity buildEntity(IchActivitySaveDTO dto) {
        IchActivity a = new IchActivity();
        a.setTitle(dto.getTitle());
        a.setType(dto.getType() != null ? dto.getType() : "OTHER");
        a.setProjectId(dto.getProjectId());
        a.setDescription(dto.getDescription());
        a.setCoverImage(dto.getCoverImage());
        a.setStartTime(dto.getStartTime());
        a.setEndTime(dto.getEndTime());
        a.setLocation(dto.getLocation());
        a.setRegionCode(dto.getRegionCode());
        a.setMaxCapacity(dto.getMaxCapacity());
        return a;
    }

    private IchActivityVO entityToVO(IchActivity e) {
        IchActivityVO vo = new IchActivityVO();
        vo.setId(e.getId());
        vo.setTitle(e.getTitle());
        vo.setType(e.getType());
        vo.setProjectId(e.getProjectId());
        vo.setDescription(e.getDescription());
        vo.setCoverImage(e.getCoverImage());
        vo.setStartTime(e.getStartTime());
        vo.setEndTime(e.getEndTime());
        vo.setLocation(e.getLocation());
        vo.setRegionCode(e.getRegionCode());
        vo.setMaxCapacity(e.getMaxCapacity());
        vo.setEnrolledCount(e.getEnrolledCount());
        vo.setCheckedCount(e.getCheckedCount());
        vo.setStatus(e.getStatus());
        vo.setCreateTime(e.getCreateTime());
        return vo;
    }
}
