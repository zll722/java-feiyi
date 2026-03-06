package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.dto.SysTagDTO;
import com.ich.entity.SysTag;
import com.ich.mapper.SysTagMapper;
import com.ich.service.SysTagService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysTagServiceImpl extends ServiceImpl<SysTagMapper, SysTag> implements SysTagService {

    @Override
    public List<SysTag> listAllTags() {
        return this.list(new LambdaQueryWrapper<SysTag>().orderByAsc(SysTag::getSortOrder));
    }

    @Override
    public void saveTag(SysTagDTO dto) {
        SysTag sysTag = BeanUtil.copyProperties(dto, SysTag.class);
        if (sysTag.getSortOrder() == null) {
            sysTag.setSortOrder(0);
        }
        this.save(sysTag);
    }

    @Override
    public void updateTag(Long id, SysTagDTO dto) {
        SysTag sysTag = BeanUtil.copyProperties(dto, SysTag.class);
        sysTag.setId(id);
        this.updateById(sysTag);
    }

    @Override
    public void deleteTag(Long id) {
        // TODO: 可在此处增加校验，例如：检查标签是否被 project_tag 关联
        this.removeById(id);
    }
}
