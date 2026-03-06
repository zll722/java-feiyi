package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.dto.SysBannerDTO;
import com.ich.entity.SysBanner;
import com.ich.mapper.SysBannerMapper;
import com.ich.service.SysBannerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysBannerServiceImpl extends ServiceImpl<SysBannerMapper, SysBanner> implements SysBannerService {

    @Override
    public List<SysBanner> listAllBanners() {
        return this.list(new LambdaQueryWrapper<SysBanner>()
                .orderByDesc(SysBanner::getSortOrder)
                .orderByDesc(SysBanner::getCreateTime));
    }

    @Override
    public List<SysBanner> listActiveBanners() {
        return this.list(new LambdaQueryWrapper<SysBanner>()
                .eq(SysBanner::getStatus, 1)
                .orderByDesc(SysBanner::getSortOrder)
                .orderByDesc(SysBanner::getCreateTime));
    }

    @Override
    public void saveBanner(SysBannerDTO dto) {
        SysBanner banner = BeanUtil.copyProperties(dto, SysBanner.class);
        if (banner.getStatus() == null) {
            banner.setStatus(1); // 默认启用
        }
        if (banner.getSortOrder() == null) {
            banner.setSortOrder(0);
        }
        this.save(banner);
    }

    @Override
    public void updateBanner(Long id, SysBannerDTO dto) {
        SysBanner banner = BeanUtil.copyProperties(dto, SysBanner.class);
        banner.setId(id);
        this.updateById(banner);
    }

    @Override
    public void deleteBanner(Long id) {
        this.removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysBanner banner = new SysBanner();
        banner.setId(id);
        banner.setStatus(status);
        this.updateById(banner);
    }
}
