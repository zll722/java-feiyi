package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.dto.UcUgcContentQueryDTO;
import com.ich.dto.UcUgcSubmitDTO;
import com.ich.entity.IchProject;
import com.ich.entity.SysUser;
import com.ich.entity.UcUgcContent;
import com.ich.mapper.UcUgcContentMapper;
import com.ich.service.IchProjectService;
import com.ich.service.SysUserService;
import com.ich.service.UcUgcContentService;
import com.ich.vo.UcUgcContentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UcUgcContentServiceImpl extends ServiceImpl<UcUgcContentMapper, UcUgcContent> implements UcUgcContentService {

    private final SysUserService sysUserService;
    private final IchProjectService ichProjectService;

    @Override
    public PageResult<UcUgcContentVO> getUgcPage(UcUgcContentQueryDTO queryDTO) {
        Page<UcUgcContent> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());

        LambdaQueryWrapper<UcUgcContent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getProjectId() != null, UcUgcContent::getProjectId, queryDTO.getProjectId())
                .eq(StrUtil.isNotBlank(queryDTO.getType()), UcUgcContent::getType, queryDTO.getType())
                .eq(queryDTO.getStatus() != null, UcUgcContent::getStatus, queryDTO.getStatus())
                .orderByDesc(UcUgcContent::getCreateTime);

        Page<UcUgcContent> ugcPage = this.page(page, wrapper);
        List<UcUgcContent> records = ugcPage.getRecords();

        if (records.isEmpty()) {
            return new PageResult<>(ugcPage.getTotal(), Collections.emptyList());
        }

        List<Long> userIds = records.stream().map(UcUgcContent::getUserId).distinct().collect(Collectors.toList());
        List<SysUser> users = sysUserService.listByIds(userIds);
        Map<Long, SysUser> userMap = users.stream().collect(Collectors.toMap(SysUser::getId, u -> u));

        List<Long> projectIds = records.stream().map(UcUgcContent::getProjectId).filter(id -> id != null).distinct().collect(Collectors.toList());
        List<IchProject> projects = projectIds.isEmpty() ? Collections.emptyList() : ichProjectService.listByIds(projectIds);
        Map<Long, IchProject> projectMap = projects.stream().collect(Collectors.toMap(IchProject::getId, p -> p));

        List<UcUgcContentVO> voList = records.stream().map(ugc -> {
            UcUgcContentVO vo = BeanUtil.copyProperties(ugc, UcUgcContentVO.class);

            SysUser u = userMap.get(ugc.getUserId());
            if (u != null) {
                vo.setUsername(u.getNickname() != null ? u.getNickname() : u.getUsername());
                vo.setUserAvatar(u.getAvatar());
            } else {
                vo.setUsername("未命名用户");
            }

            IchProject p = projectMap.get(ugc.getProjectId());
            if (p != null) {
                vo.setProjectName(p.getName());
            }

            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(ugcPage.getTotal(), voList);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        UcUgcContent content = new UcUgcContent();
        content.setId(id);
        content.setStatus(status);
        this.updateById(content);
    }

    @Override
    public Long submit(UcUgcSubmitDTO dto, Long userId) {
        UcUgcContent content = BeanUtil.copyProperties(dto, UcUgcContent.class);
        content.setUserId(userId);
        content.setStatus(0);
        this.save(content);
        return content.getId();
    }

    @Override
    public List<UcUgcContentVO> listPublicByProjectId(Long projectId) {
        LambdaQueryWrapper<UcUgcContent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UcUgcContent::getProjectId, projectId)
                .eq(UcUgcContent::getStatus, 1)
                .orderByDesc(UcUgcContent::getCreateTime);
        List<UcUgcContent> records = this.list(wrapper);
        if (records.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = records.stream().map(UcUgcContent::getUserId).distinct().collect(Collectors.toList());
        List<SysUser> users = sysUserService.listByIds(userIds);
        Map<Long, SysUser> userMap = users.stream().collect(Collectors.toMap(SysUser::getId, u -> u));
        return records.stream().map(ugc -> {
            UcUgcContentVO vo = BeanUtil.copyProperties(ugc, UcUgcContentVO.class);
            SysUser user = userMap.get(ugc.getUserId());
            if (user != null) {
                vo.setUsername(user.getNickname() != null ? user.getNickname() : user.getUsername());
                vo.setUserAvatar(user.getAvatar());
            } else {
                vo.setUsername("未命名用户");
            }
            return vo;
        }).collect(Collectors.toList());
    }
}
