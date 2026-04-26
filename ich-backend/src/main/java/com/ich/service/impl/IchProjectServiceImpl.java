package com.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ich.common.PageResult;
import com.ich.common.ResultCode;
import com.ich.dto.IchProjectQueryDTO;
import com.ich.dto.IchProjectSaveDTO;
import com.ich.entity.IchCraftStep;
import com.ich.entity.IchMedia;
import com.ich.entity.IchProject;
import com.ich.exception.BusinessException;
import com.ich.mapper.IchCraftStepMapper;
import com.ich.mapper.IchMediaMapper;
import com.ich.mapper.IchProjectMapper;
import com.ich.security.UserContext;
import com.ich.service.IchProjectService;
import com.ich.vo.IchMediaVO;
import com.ich.vo.IchProjectDetailVO;
import com.ich.vo.IchProjectVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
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
    private final IchCraftStepMapper craftStepMapper;

    @Override
    public PageResult<IchProjectVO> pageQuery(IchProjectQueryDTO dto, boolean isPortal) {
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
        if (isPortal) {
            projectMapper.increaseViewCount(id);
        }
        IchProjectDetailVO detail = projectMapper.selectProjectDetail(id);
        if (detail == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "非遗项目不存在");
        }
        if (isPortal && !"APPROVED".equals(detail.getAuditStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "非遗项目不存在或尚未通过审核");
        }

        LambdaQueryWrapper<IchCraftStep> craftStepWrapper = new LambdaQueryWrapper<>();
        craftStepWrapper.eq(IchCraftStep::getProjectId, id)
                .orderByAsc(IchCraftStep::getStepNo)
                .orderByAsc(IchCraftStep::getId);
        List<IchCraftStep> craftSteps = craftStepMapper.selectList(craftStepWrapper);
        if (craftSteps != null && !craftSteps.isEmpty()) {
            detail.setCraftSteps(craftSteps.stream().map(step -> {
                IchProjectDetailVO.CraftStepVO vo = new IchProjectDetailVO.CraftStepVO();
                vo.setStepNo(step.getStepNo());
                vo.setTitle(step.getTitle());
                vo.setContent(step.getContent());
                vo.setImageUrl(step.getImageUrl());
                return vo;
            }).collect(Collectors.toList()));
        }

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
                vo.setType(m.getType());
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

        String role = UserContext.getRole();
        if ("ADMIN".equals(role)) {
            project.setAuditStatus("APPROVED");
        } else {
            project.setAuditStatus("PENDING");
        }
        projectMapper.insert(project);
        saveCraftSteps(project.getId(), dto.getCraftSteps());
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
        saveCraftSteps(dto.getId(), dto.getCraftSteps());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        IchProject exist = projectMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "非遗项目不存在");
        }
        projectMapper.deleteById(id);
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

    private void saveCraftSteps(Long projectId, List<IchProjectSaveDTO.CraftStepDTO> craftSteps) {
        LambdaQueryWrapper<IchCraftStep> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(IchCraftStep::getProjectId, projectId);
        craftStepMapper.delete(deleteWrapper);
        if (craftSteps == null || craftSteps.isEmpty()) {
            return;
        }
        for (int i = 0; i < craftSteps.size(); i++) {
            IchProjectSaveDTO.CraftStepDTO stepDto = craftSteps.get(i);
            if (stepDto == null) {
                continue;
            }
            boolean hasContent = StringUtils.hasText(stepDto.getTitle())
                    || StringUtils.hasText(stepDto.getContent())
                    || StringUtils.hasText(stepDto.getImageUrl());
            if (!hasContent) {
                continue;
            }
            IchCraftStep step = new IchCraftStep();
            step.setProjectId(projectId);
            step.setStepNo(stepDto.getStepNo() != null ? stepDto.getStepNo() : i + 1);
            step.setTitle(stepDto.getTitle());
            step.setContent(stepDto.getContent());
            step.setImageUrl(stepDto.getImageUrl());
            craftStepMapper.insert(step);
        }
    }
}
