package com.ich.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ich.common.PageResult;
import com.ich.common.ResultCode;
import com.ich.dto.IchProjectQueryDTO;
import com.ich.dto.IchProjectSaveDTO;
import com.ich.entity.IchProject;
import com.ich.exception.BusinessException;
import com.ich.mapper.IchProjectMapper;
import com.ich.security.UserContext;
import com.ich.service.IchProjectService;
import com.ich.vo.IchProjectDetailVO;
import com.ich.vo.IchProjectVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ich.entity.IchMedia;
import com.ich.mapper.IchMediaMapper;
import com.ich.vo.IchMediaVO;
import org.springframework.beans.BeanUtils;
import java.util.stream.Collectors;

/**
 * 非遗项目 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IchProjectServiceImpl implements IchProjectService {

    private final IchProjectMapper projectMapper;
    private final IchMediaMapper mediaMapper;

    @Override
    public PageResult<IchProjectVO> pageQuery(IchProjectQueryDTO dto, boolean isPortal) {
        // 前台门户固定只查已审核通过的项目
        String auditStatus = isPortal ? "APPROVED" : dto.getAuditStatus();

        Page<IchProjectVO> page = new Page<>(dto.getCurrent(), dto.getSize());
        Page<IchProjectVO> result = projectMapper.selectProjectPage(
                page,
                dto.getName(),
                dto.getCategoryId(),
                dto.getLevelCode(),
                dto.getRegionCode(),
                dto.getProtectStatus(),
                auditStatus
        );
        return PageResult.of(result);
    }

    @Override
    public java.util.List<IchProject> listByIds(java.util.Collection<Long> idList) {
        if (idList == null || idList.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return projectMapper.selectBatchIds(idList);
    }

    @Override
    public IchProjectDetailVO getDetail(Long id, boolean isPortal) {
        IchProjectDetailVO detail = projectMapper.selectProjectDetail(id);
        if (detail == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "非遗项目不存在");
        }
        // 前台只允许查看已审核通过的项目
        if (isPortal && !"APPROVED".equals(detail.getAuditStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "非遗项目不存在或尚未通过审核");
        }
        
        // 补充多媒体资料
        LambdaQueryWrapper<IchMedia> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IchMedia::getProjectId, id);
        if (isPortal) {
            wrapper.eq(IchMedia::getAuditStatus, "APPROVED");
        }
        wrapper.orderByAsc(IchMedia::getSortOrder).orderByDesc(IchMedia::getCreateTime);
        List<IchMedia> mediaList = mediaMapper.selectList(wrapper);
        if (mediaList != null && !mediaList.isEmpty()) {
            List<IchMediaVO> mediaVOs = mediaList.stream().map(m -> {
                IchMediaVO vo = new IchMediaVO();
                BeanUtils.copyProperties(m, vo);
                vo.setType(m.getType()); // assuming string
                return vo;
            }).collect(Collectors.toList());
            detail.setMediaList(mediaVOs);
        }

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(IchProjectSaveDTO dto) {
        IchProject project = buildEntityFromDTO(dto);
        project.setSubmitterId(UserContext.getUserId());

        // 传承人提交的为待审核状态，管理员直接通过
        String role = UserContext.getRole();
        if ("ADMIN".equals(role)) {
            project.setAuditStatus("APPROVED");
        } else {
            project.setAuditStatus("PENDING");
        }
        projectMapper.insert(project);
        log.info("新增非遗项目: id={}, name={}, role={}", project.getId(), project.getName(), role);
        return project.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(IchProjectSaveDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("项目ID不能为空");
        }
        IchProject exist = projectMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "非遗项目不存在");
        }
        IchProject project = buildEntityFromDTO(dto);
        project.setId(dto.getId());
        projectMapper.updateById(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        IchProject exist = projectMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "非遗项目不存在");
        }
        projectMapper.deleteById(id);   // MyBatis-Plus 自动逻辑删除
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, String auditStatus, String remark) {
        IchProject exist = projectMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "非遗项目不存在");
        }
        IchProject update = new IchProject();
        update.setId(id);
        update.setAuditStatus(auditStatus);
        update.setAuditRemark(remark);
        projectMapper.updateById(update);
    }

    /** DTO → Entity 转换 */
    private IchProject buildEntityFromDTO(IchProjectSaveDTO dto) {
        IchProject p = new IchProject();
        p.setName(dto.getName());
        if (StringUtils.hasText(dto.getCategoryId())) {
            p.setCategoryId(Long.parseLong(dto.getCategoryId()));
        }
        p.setLevelCode(dto.getLevelCode());
        p.setRegionCode(dto.getRegionCode());
        p.setSummary(dto.getSummary());
        p.setHistory(dto.getHistory());
        p.setCraftProcess(dto.getCraftProcess());
        p.setCoverImage(dto.getCoverImage());
        if (StringUtils.hasText(dto.getProtectStatus())) {
            p.setProtectStatus(dto.getProtectStatus());
        } else {
            p.setProtectStatus("NORMAL");
        }
        p.setLongitude(dto.getLongitude());
        p.setLatitude(dto.getLatitude());
        return p;
    }
}
