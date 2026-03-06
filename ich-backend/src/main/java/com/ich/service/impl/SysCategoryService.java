package com.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ich.common.ResultCode;
import com.ich.dto.SysCategoryDTO;
import com.ich.entity.SysCategory;
import com.ich.exception.BusinessException;
import com.ich.mapper.SysCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 非遗类别 Service
 */
@Service
@RequiredArgsConstructor
public class SysCategoryService {

    private final SysCategoryMapper categoryMapper;

    /** 查询所有类别（按 sort_order 排序） */
    public List<SysCategory> listAll() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<SysCategory>()
                        .orderByAsc(SysCategory::getSortOrder)
        );
    }

    /** 新增类别 */
    @Transactional(rollbackFor = Exception.class)
    public Long save(SysCategoryDTO dto) {
        // 名字唯一性校验
        long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<SysCategory>().eq(SysCategory::getName, dto.getName())
        );
        if (count > 0) {
            throw new BusinessException("类别名称已存在：" + dto.getName());
        }
        SysCategory category = new SysCategory();
        category.setName(dto.getName());
        category.setParentId(dto.getParentId());
        category.setIcon(dto.getIcon());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        category.setDescription(dto.getDescription());
        categoryMapper.insert(category);
        return category.getId();
    }

    /** 修改类别 */
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, SysCategoryDTO dto) {
        SysCategory exist = categoryMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "类别不存在");
        }
        SysCategory update = new SysCategory();
        update.setId(id);
        update.setName(dto.getName());
        update.setParentId(dto.getParentId());
        update.setIcon(dto.getIcon());
        update.setSortOrder(dto.getSortOrder());
        update.setDescription(dto.getDescription());
        categoryMapper.updateById(update);
    }

    /** 逻辑删除类别 */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        // 检查是否有子类别
        long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<SysCategory>().eq(SysCategory::getParentId, id)
        );
        if (childCount > 0) {
            throw new BusinessException("该类别下存在子类别，请先删除子类别");
        }
        categoryMapper.deleteById(id);
    }
}
