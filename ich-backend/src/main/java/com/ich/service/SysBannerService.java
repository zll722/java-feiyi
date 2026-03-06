package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.dto.SysBannerDTO;
import com.ich.entity.SysBanner;

import java.util.List;

public interface SysBannerService extends IService<SysBanner> {
    
    List<SysBanner> listAllBanners();

    /** 前台: 仅返回已启用 (status=1) 的轮播图 */
    List<SysBanner> listActiveBanners();

    void saveBanner(SysBannerDTO dto);

    void updateBanner(Long id, SysBannerDTO dto);

    void deleteBanner(Long id);
    
    void updateStatus(Long id, Integer status);
}
