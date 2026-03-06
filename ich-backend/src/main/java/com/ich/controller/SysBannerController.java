package com.ich.controller;

import com.ich.common.Result;
import com.ich.dto.SysBannerDTO;
import com.ich.entity.SysBanner;
import com.ich.service.SysBannerService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图管理控制器
 */
@RestController
public class SysBannerController {

    private final SysBannerService sysBannerService;

    public SysBannerController(SysBannerService sysBannerService) {
        this.sysBannerService = sysBannerService;
    }

    // =================== 前台公开接口 ===================

    /**
     * GET /api/portal/banners — 获取已启用的轮播图（公开，无需鉴权）
     */
    @GetMapping("/api/portal/banners")
    public Result<List<SysBanner>> portalBanners() {
        return Result.success(sysBannerService.listActiveBanners());
    }

    // =================== 管理员接口 ===================

    @GetMapping("/api/admin/banners/list")
    public Result<List<SysBanner>> listAllBanners() {
        return Result.success(sysBannerService.listAllBanners());
    }

    @PostMapping("/api/admin/banners")
    public Result<Void> saveBanner(@Validated @RequestBody SysBannerDTO dto) {
        sysBannerService.saveBanner(dto);
        return Result.success();
    }

    @PutMapping("/api/admin/banners/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @Validated @RequestBody SysBannerDTO dto) {
        sysBannerService.updateBanner(id, dto);
        return Result.success();
    }

    @DeleteMapping("/api/admin/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        sysBannerService.deleteBanner(id);
        return Result.success();
    }

    @PutMapping("/api/admin/banners/{id}/status/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        sysBannerService.updateStatus(id, status);
        return Result.success();
    }
}
