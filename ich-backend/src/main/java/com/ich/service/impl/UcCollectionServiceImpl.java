package com.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ich.common.PageResult;
import com.ich.dto.UcCollectionQueryDTO;
import com.ich.entity.UcCollection;
import com.ich.mapper.UcCollectionMapper;
import com.ich.security.UserContext;
import com.ich.service.UcCollectionService;
import com.ich.vo.UcCollectionVO;
import com.ich.mapper.IchProjectMapper;
import com.ich.mapper.InheritorProfileMapper;
import com.ich.mapper.InheritorArtworkMapper;
import com.ich.entity.IchProject;
import com.ich.entity.InheritorProfile;
import com.ich.entity.InheritorArtwork;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UcCollectionServiceImpl implements UcCollectionService {

    private final UcCollectionMapper collectionMapper;
    private final IchProjectMapper projectMapper;
    private final InheritorProfileMapper profileMapper;
    private final InheritorArtworkMapper artworkMapper;

    @Override
    public PageResult<UcCollectionVO> pageQueryMyCollections(UcCollectionQueryDTO dto) {
        Long userId = UserContext.getUserId();

        LambdaQueryWrapper<UcCollection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UcCollection::getUserId, userId);
        if (StringUtils.hasText(dto.getTargetType())) {
            wrapper.eq(UcCollection::getTargetType, dto.getTargetType());
        }
        wrapper.orderByDesc(UcCollection::getCreateTime);

        Page<UcCollection> pageParam = new Page<>(dto.getCurrent(), dto.getSize());
        Page<UcCollection> pageResult = collectionMapper.selectPage(pageParam, wrapper);

        List<UcCollectionVO> voList = pageResult.getRecords().stream().map(c -> {
            UcCollectionVO vo = new UcCollectionVO();
            vo.setId(c.getId());
            vo.setUserId(c.getUserId());
            vo.setTargetType(c.getTargetType());
            vo.setTargetId(c.getTargetId());
            vo.setCreateTime(c.getCreateTime());

            if ("PROJECT".equals(c.getTargetType())) {
                IchProject p = projectMapper.selectById(c.getTargetId());
                if (p != null) {
                    vo.setTargetName(p.getName());
                    vo.setTargetCover(p.getCoverImage());
                    vo.setTargetDesc(p.getSummary());
                }
            } else if ("INHERITOR".equals(c.getTargetType())) {
                InheritorProfile p = profileMapper.selectById(c.getTargetId());
                if (p != null) {
                    vo.setTargetName(p.getRealName());
                    vo.setTargetCover(p.getCertUrl());
                    vo.setTargetDesc(p.getSpecialty());
                }
            } else if ("ARTWORK".equals(c.getTargetType())) {
                InheritorArtwork a = artworkMapper.selectById(c.getTargetId());
                if (a != null) {
                    vo.setTargetName(a.getTitle());
                    String cover = "";
                    if (a.getImages() != null && a.getImages().startsWith("[")) {
                        try {
                           String[] arr = a.getImages().replace("[","").replace("]","").replace("\"","").split(",");
                           if(arr.length > 0) cover = arr[0].trim();
                        } catch(Exception e) {}
                    }
                    vo.setTargetCover(cover);
                    vo.setTargetDesc(a.getDescription());
                }
            }

            return vo;
        }).collect(Collectors.toList());

        PageResult<UcCollectionVO> result = new PageResult<>();
        result.setRecords(voList);
        result.setTotal(pageResult.getTotal());
        result.setCurrent(pageResult.getCurrent());
        result.setSize(pageResult.getSize());
        result.setPages(pageResult.getPages());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleCollection(String targetType, Long targetId) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<UcCollection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UcCollection::getUserId, userId)
               .eq(UcCollection::getTargetType, targetType)
               .eq(UcCollection::getTargetId, targetId);

        UcCollection exist = collectionMapper.selectOne(wrapper);
        if (exist == null) {
            UcCollection c = new UcCollection();
            c.setUserId(userId);
            c.setTargetType(targetType);
            c.setTargetId(targetId);
            collectionMapper.insert(c);
            syncProjectCollectCount(targetType, targetId);
        } else {
            collectionMapper.deleteById(exist.getId());
            syncProjectCollectCount(targetType, targetId);
        }
    }

    @Override
    public boolean isCollected(String targetType, Long targetId) {
        if (UserContext.getUserId() == null) return false;
        Long count = collectionMapper.selectCount(new LambdaQueryWrapper<UcCollection>()
                .eq(UcCollection::getUserId, UserContext.getUserId())
                .eq(UcCollection::getTargetType, targetType)
                .eq(UcCollection::getTargetId, targetId));
        return count > 0;
    }

    private void syncProjectCollectCount(String targetType, Long targetId) {
        if (!"PROJECT".equals(targetType) || targetId == null) {
            return;
        }
        IchProject updateObj = new IchProject();
        updateObj.setId(targetId);
        updateObj.setCollectCount(projectMapper.countCollectionsByProjectId(targetId));
        projectMapper.updateById(updateObj);
    }
}
