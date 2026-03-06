package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.dto.InheritorPostQueryDTO;
import com.ich.entity.InheritorPost;
import com.ich.entity.InheritorProfile;
import com.ich.mapper.InheritorPostMapper;
import com.ich.service.InheritorPostService;
import com.ich.service.InheritorService;
import com.ich.vo.InheritorPostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InheritorPostServiceImpl extends ServiceImpl<InheritorPostMapper, InheritorPost> implements InheritorPostService {

    private final InheritorService inheritorService;

    @Override
    public PageResult<InheritorPostVO> getPostPage(InheritorPostQueryDTO queryDTO) {
        Page<InheritorPost> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<InheritorPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getInheritorId() != null, InheritorPost::getInheritorId, queryDTO.getInheritorId())
               .like(StrUtil.isNotBlank(queryDTO.getContent()), InheritorPost::getContent, queryDTO.getContent())
               .orderByDesc(InheritorPost::getCreateTime);

        Page<InheritorPost> postPage = this.page(page, wrapper);
        List<InheritorPost> records = postPage.getRecords();
        
        if (records.isEmpty()) {
            return new PageResult<>(postPage.getTotal(), Collections.emptyList());
        }

        List<Long> inheritorIds = records.stream().map(InheritorPost::getInheritorId).distinct().collect(Collectors.toList());
        List<InheritorProfile> profiles = inheritorService.listByIds(inheritorIds);
        Map<Long, InheritorProfile> profileMap = profiles.stream().collect(Collectors.toMap(InheritorProfile::getId, p -> p));

        List<InheritorPostVO> voList = records.stream().map(post -> {
            InheritorPostVO vo = BeanUtil.copyProperties(post, InheritorPostVO.class);
            InheritorProfile p = profileMap.get(post.getInheritorId());
            if (p != null) {
                vo.setInheritorName(p.getRealName());
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(postPage.getTotal(), voList);
    }
}
