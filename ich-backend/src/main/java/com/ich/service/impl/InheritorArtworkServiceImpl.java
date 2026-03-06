package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.dto.InheritorArtworkQueryDTO;
import com.ich.entity.IchProject;
import com.ich.entity.InheritorArtwork;
import com.ich.entity.InheritorProfile;
import com.ich.mapper.InheritorArtworkMapper;
import com.ich.service.IchProjectService;
import com.ich.service.InheritorArtworkService;
import com.ich.service.InheritorService;
import com.ich.vo.InheritorArtworkVO;
import com.ich.dto.InheritorArtworkSaveDTO;
import com.ich.service.InheritorService;
import com.ich.vo.InheritorArtworkVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InheritorArtworkServiceImpl extends ServiceImpl<InheritorArtworkMapper, InheritorArtwork> implements InheritorArtworkService {

    private final InheritorService inheritorService;
    private final IchProjectService ichProjectService;

    @Override
    public PageResult<InheritorArtworkVO> getArtworkPage(InheritorArtworkQueryDTO queryDTO) {
        Page<InheritorArtwork> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<InheritorArtwork> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getInheritorId() != null, InheritorArtwork::getInheritorId, queryDTO.getInheritorId())
               .eq(queryDTO.getProjectId() != null, InheritorArtwork::getProjectId, queryDTO.getProjectId())
               .like(StrUtil.isNotBlank(queryDTO.getTitle()), InheritorArtwork::getTitle, queryDTO.getTitle())
               .orderByDesc(InheritorArtwork::getCreateTime);

        Page<InheritorArtwork> artworkPage = this.page(page, wrapper);
        List<InheritorArtwork> records = artworkPage.getRecords();
        
        if (records.isEmpty()) {
            return new PageResult<>(artworkPage.getTotal(), Collections.emptyList());
        }

        List<Long> inheritorIds = records.stream().map(InheritorArtwork::getInheritorId).distinct().collect(Collectors.toList());
        List<InheritorProfile> profiles = inheritorService.listByIds(inheritorIds);
        Map<Long, InheritorProfile> profileMap = profiles.stream().collect(Collectors.toMap(InheritorProfile::getId, p -> p));

        List<Long> projectIds = records.stream().map(InheritorArtwork::getProjectId).filter(id -> id != null).distinct().collect(Collectors.toList());
        List<IchProject> projects = projectIds.isEmpty() ? Collections.emptyList() : ichProjectService.listByIds(projectIds);
        Map<Long, IchProject> projectMap = projects.stream().collect(Collectors.toMap(IchProject::getId, p -> p));

        List<InheritorArtworkVO> voList = records.stream().map(aw -> {
            InheritorArtworkVO vo = BeanUtil.copyProperties(aw, InheritorArtworkVO.class);
            
            InheritorProfile p = profileMap.get(aw.getInheritorId());
            if (p != null) {
                vo.setInheritorName(p.getRealName());
            }

            if (aw.getProjectId() != null) {
                IchProject prj = projectMap.get(aw.getProjectId());
                if (prj != null) {
                    vo.setProjectName(prj.getName());
                }
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(artworkPage.getTotal(), voList);
    }

    @Override
    public InheritorArtworkVO getArtworkDetail(Long id, Long inheritorId) {
        InheritorArtwork artwork = this.getById(id);
        if (artwork == null || (inheritorId != null && !artwork.getInheritorId().equals(inheritorId))) {
            throw new RuntimeException("作品不存在或无权访问");
        }
        InheritorArtworkVO vo = BeanUtil.copyProperties(artwork, InheritorArtworkVO.class);
        
        InheritorProfile p = inheritorService.listByIds(java.util.Collections.singletonList(artwork.getInheritorId())).stream().findFirst().orElse(null);
        if (p != null) {
            vo.setInheritorName(p.getRealName());
        }

        if (artwork.getProjectId() != null) {
            IchProject prj = ichProjectService.listByIds(java.util.Collections.singletonList(artwork.getProjectId())).stream().findFirst().orElse(null);
            if (prj != null) {
                vo.setProjectName(prj.getName());
            }
        }
        return vo;
    }

    @Override
    public void saveArtwork(InheritorArtworkSaveDTO dto, Long inheritorId) {
        InheritorArtwork artwork = BeanUtil.copyProperties(dto, InheritorArtwork.class);
        artwork.setInheritorId(inheritorId);
        artwork.setViewCount(0);
        this.save(artwork);
    }

    @Override
    public void updateArtwork(InheritorArtworkSaveDTO dto, Long inheritorId) {
        InheritorArtwork exist = this.getById(dto.getId());
        if (exist == null || !exist.getInheritorId().equals(inheritorId)) {
            throw new RuntimeException("作品不存在或无权修改");
        }
        InheritorArtwork artwork = BeanUtil.copyProperties(dto, InheritorArtwork.class);
        // keep inherited
        artwork.setInheritorId(inheritorId);
        this.updateById(artwork);
    }

    @Override
    public void deleteArtwork(Long id, Long inheritorId) {
        InheritorArtwork exist = this.getById(id);
        if (exist == null || !exist.getInheritorId().equals(inheritorId)) {
            throw new RuntimeException("作品不存在或无权删除");
        }
        this.removeById(id);
    }
}
