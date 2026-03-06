package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.dto.UcCommentQueryDTO;
import com.ich.dto.UcCommentSaveDTO;
import com.ich.entity.SysUser;
import com.ich.entity.UcComment;
import com.ich.entity.IchProject;
import com.ich.mapper.UcCommentMapper;
import com.ich.mapper.IchProjectMapper;
import com.ich.service.SysUserService;
import com.ich.service.UcCommentService;
import com.ich.vo.UcCommentVO;
import com.ich.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UcCommentServiceImpl extends ServiceImpl<UcCommentMapper, UcComment> implements UcCommentService {

    private final SysUserService sysUserService;
    private final IchProjectMapper projectMapper;

    @Override
    public PageResult<UcCommentVO> getCommentPage(UcCommentQueryDTO queryDTO) {
        Page<UcComment> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<UcComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(queryDTO.getTargetType()), UcComment::getTargetType, queryDTO.getTargetType())
               .eq(queryDTO.getTargetId() != null, UcComment::getTargetId, queryDTO.getTargetId())
               .like(StrUtil.isNotBlank(queryDTO.getContent()), UcComment::getContent, queryDTO.getContent())
               .eq(queryDTO.getStatus() != null, UcComment::getStatus, queryDTO.getStatus())
               .orderByDesc(UcComment::getCreateTime);

        Page<UcComment> commentPage = this.page(page, wrapper);
        List<UcComment> records = commentPage.getRecords();
        
        if (records.isEmpty()) {
            return new PageResult<>(commentPage.getTotal(), List.of());
        }

        // 批量查询用户信息转 VO
        List<Long> userIds = records.stream().map(UcComment::getUserId).distinct().collect(Collectors.toList());
        List<SysUser> users = sysUserService.listByIds(userIds);
        Map<Long, SysUser> userMap = users.stream().collect(Collectors.toMap(SysUser::getId, u -> u));

        List<UcCommentVO> voList = records.stream().map(comment -> {
            UcCommentVO vo = BeanUtil.copyProperties(comment, UcCommentVO.class);
            SysUser u = userMap.get(comment.getUserId());
            if (u != null) {
                vo.setUsername(u.getNickname() != null ? u.getNickname() : u.getUsername());
                vo.setUserAvatar(u.getAvatar());
            } else {
                vo.setUsername("未命名用户");
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(commentPage.getTotal(), voList);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        UcComment comment = new UcComment();
        comment.setId(id);
        comment.setStatus(status);
        this.updateById(comment);
    }

    @Override
    public PageResult<UcCommentVO> getPublicCommentPage(UcCommentQueryDTO queryDTO) {
        queryDTO.setStatus(1); // 仅查询正常显示状态的评论
        return getCommentPage(queryDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void postComment(UcCommentSaveDTO dto) {
        UcComment comment = new UcComment();
        comment.setTargetType(dto.getTargetType());
        comment.setTargetId(dto.getTargetId());
        comment.setContent(dto.getContent());
        comment.setScore(dto.getScore());
        comment.setParentId(dto.getParentId());
        comment.setStatus(1); // 默认正常
        comment.setUserId(UserContext.getUserId());
        this.save(comment);

        // 如果是对项目的评分评论，更新项目平均分
        if ("PROJECT".equals(dto.getTargetType())) {
            IchProject project = projectMapper.selectById(dto.getTargetId());
            if (project != null) {
                int currentCount = project.getCommentCount() != null ? project.getCommentCount() : 0;
                BigDecimal currentScore = project.getScoreAvg() != null ? project.getScoreAvg() : BigDecimal.ZERO;
                
                int newCount = currentCount + 1;
                BigDecimal totalScore = currentScore.multiply(new BigDecimal(currentCount));
                
                BigDecimal addScore = dto.getScore() != null ? new BigDecimal(dto.getScore()) : BigDecimal.valueOf(5); // 没打分默认5星算
                BigDecimal newAvgScore = totalScore.add(addScore).divide(new BigDecimal(newCount), 1, RoundingMode.HALF_UP);

                IchProject updateObj = new IchProject();
                updateObj.setId(project.getId());
                updateObj.setCommentCount(newCount);
                updateObj.setScoreAvg(newAvgScore);
                projectMapper.updateById(updateObj);
            }
        }
    }
}
