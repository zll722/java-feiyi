package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.dto.UcConsultationQueryDTO;
import com.ich.entity.InheritorProfile;
import com.ich.entity.SysUser;
import com.ich.entity.UcConsultation;
import com.ich.mapper.UcConsultationMapper;
import com.ich.service.InheritorService;
import com.ich.service.SysUserService;
import com.ich.service.UcConsultationService;
import com.ich.vo.UcConsultationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UcConsultationServiceImpl extends ServiceImpl<UcConsultationMapper, UcConsultation> implements UcConsultationService {

    private final SysUserService sysUserService;
    private final InheritorService inheritorService;

    @Override
    public PageResult<UcConsultationVO> getConsultationPage(UcConsultationQueryDTO queryDTO) {
        Page<UcConsultation> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<UcConsultation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getInheritorId() != null, UcConsultation::getInheritorId, queryDTO.getInheritorId())
               .eq(StrUtil.isNotBlank(queryDTO.getStatus()), UcConsultation::getStatus, queryDTO.getStatus())
               .like(StrUtil.isNotBlank(queryDTO.getQuestion()), UcConsultation::getQuestion, queryDTO.getQuestion())
               .orderByDesc(UcConsultation::getCreateTime);

        Page<UcConsultation> consultationPage = this.page(page, wrapper);
        List<UcConsultation> records = consultationPage.getRecords();
        
        if (records.isEmpty()) {
            return new PageResult<>(consultationPage.getTotal(), Collections.emptyList());
        }

        List<Long> userIds = records.stream().map(UcConsultation::getUserId).distinct().collect(Collectors.toList());
        List<SysUser> users = sysUserService.listByIds(userIds);
        Map<Long, SysUser> userMap = users.stream().collect(Collectors.toMap(SysUser::getId, u -> u));

        List<Long> inheritorIds = records.stream().map(UcConsultation::getInheritorId).distinct().collect(Collectors.toList());
        List<InheritorProfile> profiles = inheritorService.listByIds(inheritorIds);
        Map<Long, InheritorProfile> profileMap = profiles.stream().collect(Collectors.toMap(InheritorProfile::getId, p -> p));

        List<UcConsultationVO> voList = records.stream().map(c -> {
            UcConsultationVO vo = BeanUtil.copyProperties(c, UcConsultationVO.class);
            
            SysUser u = userMap.get(c.getUserId());
            if (u != null) {
                vo.setUsername(u.getNickname() != null ? u.getNickname() : u.getUsername());
                vo.setUserAvatar(u.getAvatar());
            } else {
                vo.setUsername("未命名用户");
            }

            InheritorProfile p = profileMap.get(c.getInheritorId());
            if (p != null) {
                vo.setInheritorName(p.getRealName());
            } else {
                vo.setInheritorName("未知传承人");
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(consultationPage.getTotal(), voList);
    }

    @Override
    public void replyConsultation(Long id, Long inheritorId, String answer) {
        UcConsultation exist = this.getById(id);
        if (exist == null || !exist.getInheritorId().equals(inheritorId)) {
            throw new RuntimeException("咨询不存在或无权回复");
        }
        exist.setAnswer(answer);
        exist.setAnswerTime(java.time.LocalDateTime.now());
        exist.setStatus("ANSWERED");
        this.updateById(exist);
    }

    @Override
    public void submitConsultation(Long inheritorId, String question) {
        UcConsultation consultation = new UcConsultation();
        consultation.setUserId(com.ich.security.UserContext.getUserId());
        consultation.setInheritorId(inheritorId);
        consultation.setQuestion(question);
        consultation.setStatus("PENDING");
        consultation.setCreateTime(java.time.LocalDateTime.now());
        this.save(consultation);
    }

    @Override
    public PageResult<UcConsultationVO> getMyConsultations(int current, int size) {
        Long userId = com.ich.security.UserContext.getUserId();
        Page<UcConsultation> page = new Page<>(current, size);
        LambdaQueryWrapper<UcConsultation> wrapper = new LambdaQueryWrapper<UcConsultation>()
                .eq(UcConsultation::getUserId, userId)
                .orderByDesc(UcConsultation::getCreateTime);
        Page<UcConsultation> resultPage = this.page(page, wrapper);
        List<UcConsultation> records = resultPage.getRecords();
        if (records.isEmpty()) {
            return new PageResult<>(resultPage.getTotal(), Collections.emptyList());
        }
        List<Long> inheritorIds = records.stream().map(UcConsultation::getInheritorId).distinct().collect(Collectors.toList());
        List<InheritorProfile> profiles = inheritorService.listByIds(inheritorIds);
        Map<Long, InheritorProfile> profileMap = profiles.stream().collect(Collectors.toMap(InheritorProfile::getId, p -> p));

        List<UcConsultationVO> voList = records.stream().map(c -> {
            UcConsultationVO vo = BeanUtil.copyProperties(c, UcConsultationVO.class);
            InheritorProfile p = profileMap.get(c.getInheritorId());
            vo.setInheritorName(p != null ? p.getRealName() : "未知传承人");
            return vo;
        }).collect(Collectors.toList());
        return new PageResult<>(resultPage.getTotal(), voList);
    }
}

