package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.dto.IchClueQueryDTO;
import com.ich.dto.IchClueSaveDTO;
import com.ich.entity.IchClue;
import com.ich.entity.SysUser;
import com.ich.mapper.IchClueMapper;
import com.ich.security.UserContext;
import com.ich.service.IchClueService;
import com.ich.service.SysUserService;
import com.ich.vo.IchClueVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IchClueServiceImpl extends ServiceImpl<IchClueMapper, IchClue> implements IchClueService {

    private final SysUserService sysUserService;

    @Override
    public PageResult<IchClueVO> getCluePage(IchClueQueryDTO queryDTO) {
        Page<IchClue> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<IchClue> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(queryDTO.getName()), IchClue::getName, queryDTO.getName())
               .eq(StrUtil.isNotBlank(queryDTO.getRegionCode()), IchClue::getRegionCode, queryDTO.getRegionCode())
               .eq(StrUtil.isNotBlank(queryDTO.getStatus()), IchClue::getStatus, queryDTO.getStatus())
               .orderByDesc(IchClue::getCreateTime);

        Page<IchClue> cluePage = this.page(page, wrapper);
        List<IchClue> records = cluePage.getRecords();
        
        if (records.isEmpty()) {
            return new PageResult<>(cluePage.getTotal(), Collections.emptyList());
        }

        List<Long> userIds = records.stream().map(IchClue::getReporterId).distinct().collect(Collectors.toList());
        List<SysUser> users = sysUserService.listByIds(userIds);
        Map<Long, SysUser> userMap = users.stream().collect(Collectors.toMap(SysUser::getId, u -> u));

        List<IchClueVO> voList = records.stream().map(clue -> {
            IchClueVO vo = BeanUtil.copyProperties(clue, IchClueVO.class);
            SysUser u = userMap.get(clue.getReporterId());
            if (u != null) {
                vo.setReporterName(u.getNickname() != null ? u.getNickname() : u.getUsername());
            } else {
                vo.setReporterName("匿名用户");
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(cluePage.getTotal(), voList);
    }

    @Override
    public void auditClue(Long id, String status, String remark, Long auditorId) {
        IchClue clue = new IchClue();
        clue.setId(id);
        clue.setStatus(status);
        clue.setAuditRemark(remark);
        clue.setAuditorId(auditorId);
        clue.setAuditTime(LocalDateTime.now());
        updateById(clue);
    }

    @Override
    public void submitClue(IchClueSaveDTO dto) {
        IchClue clue = new IchClue();
        clue.setReporterId(UserContext.getUserId());
        clue.setName(dto.getName());
        clue.setCategoryId(dto.getCategoryId());
        clue.setRegionCode(dto.getRegionCode());
        clue.setDescription(dto.getDescription());
        clue.setContactInfo(dto.getContactInfo());
        clue.setStatus("PENDING");
        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                clue.setImages(mapper.writeValueAsString(dto.getImages()));
            } catch(Exception e) {}
        }
        save(clue);
    }

    @Override
    public PageResult<IchClueVO> getMyCluePage(IchClueQueryDTO queryDTO) {
        Long userId = UserContext.getUserId();
        
        LambdaQueryWrapper<IchClue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IchClue::getReporterId, userId);
        
        if (StringUtils.hasText(queryDTO.getName())) {
            wrapper.like(IchClue::getName, queryDTO.getName());
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            wrapper.eq(IchClue::getStatus, queryDTO.getStatus());
        }
        
        wrapper.orderByDesc(IchClue::getCreateTime);
        
        Page<IchClue> pageParam = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        Page<IchClue> resultPage = page(pageParam, wrapper);
        
        List<IchClueVO> voList = resultPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        
        PageResult<IchClueVO> pageResult = new PageResult<>();
        pageResult.setRecords(voList);
        pageResult.setTotal(resultPage.getTotal());
        pageResult.setCurrent(resultPage.getCurrent());
        pageResult.setSize(resultPage.getSize());
        pageResult.setPages(resultPage.getPages());
        
        return pageResult;
    }

    private IchClueVO convertToVO(IchClue clue) {
        IchClueVO vo = BeanUtil.copyProperties(clue, IchClueVO.class);
        // For my clues, the reporter is the current user.
        // We can fetch the user details or rely on UserContext for basic info.
        // To be consistent with getCluePage, we fetch the user.
        SysUser u = sysUserService.getById(clue.getReporterId());
        if (u != null) {
            vo.setReporterName(u.getNickname() != null ? u.getNickname() : u.getUsername());
        } else {
            vo.setReporterName("匿名用户"); // Should not happen for own clues
        }
        return vo;
    }
}
