package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.dto.InheritorLogQueryDTO;
import com.ich.dto.InheritorLogSaveDTO;
import com.ich.entity.IchProject;
import com.ich.entity.InheritorLog;
import com.ich.entity.InheritorProfile;
import com.ich.mapper.InheritorLogMapper;
import com.ich.service.IchProjectService;
import com.ich.service.InheritorLogService;
import com.ich.service.InheritorService;
import com.ich.vo.InheritorLogVO;
import com.ich.vo.PortalInheritorLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InheritorLogServiceImpl extends ServiceImpl<InheritorLogMapper, InheritorLog> implements InheritorLogService {

    private final InheritorService inheritorService;
    private final IchProjectService ichProjectService;

    @Override
    public PageResult<InheritorLogVO> getLogPage(InheritorLogQueryDTO queryDTO) {
        Page<InheritorLog> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());

        LambdaQueryWrapper<InheritorLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getInheritorId() != null, InheritorLog::getInheritorId, queryDTO.getInheritorId())
                .eq(queryDTO.getProjectId() != null, InheritorLog::getProjectId, queryDTO.getProjectId())
                .like(StrUtil.isNotBlank(queryDTO.getTitle()), InheritorLog::getTitle, queryDTO.getTitle())
                .eq(queryDTO.getStatus() != null, InheritorLog::getStatus, queryDTO.getStatus())
                .orderByDesc(InheritorLog::getCreateTime);

        Page<InheritorLog> logPage = this.page(page, wrapper);
        List<InheritorLog> records = logPage.getRecords();

        if (records.isEmpty()) {
            return new PageResult<>(logPage.getTotal(), Collections.emptyList());
        }

        List<Long> inheritorIds = records.stream().map(InheritorLog::getInheritorId).distinct().collect(Collectors.toList());
        List<InheritorProfile> profiles = inheritorService.listByIds(inheritorIds);
        Map<Long, InheritorProfile> profileMap = profiles.stream().collect(Collectors.toMap(InheritorProfile::getId, p -> p));

        List<Long> projectIds = records.stream().map(InheritorLog::getProjectId).filter(id -> id != null).distinct().collect(Collectors.toList());
        List<IchProject> projects = projectIds.isEmpty() ? Collections.emptyList() : ichProjectService.listByIds(projectIds);
        Map<Long, IchProject> projectMap = projects.stream().collect(Collectors.toMap(IchProject::getId, p -> p));

        List<InheritorLogVO> voList = records.stream().map(log -> {
            InheritorLogVO vo = BeanUtil.copyProperties(log, InheritorLogVO.class);

            InheritorProfile p = profileMap.get(log.getInheritorId());
            if (p != null) {
                vo.setInheritorName(p.getRealName());
            }

            if (log.getProjectId() != null) {
                IchProject prj = projectMap.get(log.getProjectId());
                if (prj != null) {
                    vo.setProjectName(prj.getName());
                }
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(logPage.getTotal(), voList);
    }

    @Override
    public InheritorLogVO getLogDetail(Long id, Long inheritorId) {
        InheritorLog log = this.getById(id);
        if (log == null || (inheritorId != null && !log.getInheritorId().equals(inheritorId))) {
            throw new RuntimeException("日志不存在或无权访问");
        }
        InheritorLogVO vo = BeanUtil.copyProperties(log, InheritorLogVO.class);

        InheritorProfile p = inheritorService.listByIds(java.util.Collections.singletonList(log.getInheritorId())).stream().findFirst().orElse(null);
        if (p != null) {
            vo.setInheritorName(p.getRealName());
        }

        if (log.getProjectId() != null) {
            IchProject prj = ichProjectService.listByIds(java.util.Collections.singletonList(log.getProjectId())).stream().findFirst().orElse(null);
            if (prj != null) {
                vo.setProjectName(prj.getName());
            }
        }
        return vo;
    }

    @Override
    public void saveLog(InheritorLogSaveDTO dto, Long inheritorId) {
        InheritorLog log = BeanUtil.copyProperties(dto, InheritorLog.class);
        log.setInheritorId(inheritorId);
        if (log.getStatus() == null) {
            log.setStatus(1);
        }
        this.save(log);
    }

    @Override
    public void updateLog(InheritorLogSaveDTO dto, Long inheritorId) {
        InheritorLog exist = this.getById(dto.getId());
        if (exist == null || !exist.getInheritorId().equals(inheritorId)) {
            throw new RuntimeException("日志不存在或无权修改");
        }
        InheritorLog log = BeanUtil.copyProperties(dto, InheritorLog.class);
        log.setInheritorId(inheritorId);
        this.updateById(log);
    }

    @Override
    public void deleteLog(Long id, Long inheritorId) {
        InheritorLog exist = this.getById(id);
        if (exist == null || !exist.getInheritorId().equals(inheritorId)) {
            throw new RuntimeException("日志不存在或无权删除");
        }
        this.removeById(id);
    }

    @Override
    public List<PortalInheritorLogVO> listPublicLogsByInheritorId(Long inheritorId) {
        LambdaQueryWrapper<InheritorLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InheritorLog::getInheritorId, inheritorId)
                .eq(InheritorLog::getStatus, 1)
                .orderByDesc(InheritorLog::getCreateTime);
        List<InheritorLog> logs = this.list(wrapper);
        if (logs.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> projectIds = logs.stream().map(InheritorLog::getProjectId).filter(id -> id != null).distinct().collect(Collectors.toList());
        List<IchProject> projects = projectIds.isEmpty() ? Collections.emptyList() : ichProjectService.listByIds(projectIds);
        Map<Long, String> projectNameMap = projects.stream().collect(Collectors.toMap(IchProject::getId, IchProject::getName));
        return logs.stream().map(log -> {
            PortalInheritorLogVO vo = BeanUtil.copyProperties(log, PortalInheritorLogVO.class);
            vo.setProjectName(projectNameMap.get(log.getProjectId()));
            return vo;
        }).collect(Collectors.toList());
    }
}
