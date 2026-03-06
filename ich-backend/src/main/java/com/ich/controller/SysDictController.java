package com.ich.controller;

import com.ich.common.Result;
import com.ich.dto.SysCategoryDTO;
import com.ich.entity.SysCategory;
import com.ich.security.RequireRole;
import com.ich.service.impl.SysCategoryService;
import com.ich.service.impl.SysRegionService;
import com.ich.vo.RegionTreeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字典控制器（地区 + 类别）
 *
 * <p>地区树和类别列表均为公开接口（前台级联选择器需要）
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SysDictController {

    private final SysRegionService   regionService;
    private final SysCategoryService categoryService;

    // ============================================================
    // 地区接口（全部公开）
    // ============================================================

    /**
     * 获取山东省三级行政区划树（供 Cascader 使用）
     * GET /api/portal/regions/tree
     */
    @GetMapping("/portal/regions/tree")
    public Result<List<RegionTreeVO>> regionTree() {
        return Result.ok(regionService.getRegionTree());
    }

    /**
     * 获取地级市列表（扁平，供地图/下拉使用）
     * GET /api/portal/regions/cities
     */
    @GetMapping("/portal/regions/cities")
    public Result<List<RegionTreeVO>> cityList() {
        return Result.ok(regionService.getCityList());
    }

    // ============================================================
    // 类别接口（查询公开，增删改需 ADMIN）
    // ============================================================

    /**
     * 获取所有非遗类别（公开，用于下拉筛选）
     * GET /api/portal/categories
     */
    @GetMapping("/portal/categories")
    public Result<List<SysCategory>> listCategories() {
        return Result.ok(categoryService.listAll());
    }

    /**
     * 新增类别（ADMIN）
     * POST /api/admin/categories
     */
    @PostMapping("/admin/categories")
    @RequireRole("ADMIN")
    public Result<Long> saveCategory(@RequestBody @Valid SysCategoryDTO dto) {
        return Result.ok(categoryService.save(dto));
    }

    /**
     * 修改类别（ADMIN）
     * PUT /api/admin/categories/{id}
     */
    @PutMapping("/admin/categories/{id}")
    @RequireRole("ADMIN")
    public Result<Void> updateCategory(@PathVariable Long id,
                                       @RequestBody @Valid SysCategoryDTO dto) {
        categoryService.update(id, dto);
        return Result.ok();
    }

    /**
     * 删除类别（ADMIN，含软删除前置校验）
     * DELETE /api/admin/categories/{id}
     */
    @DeleteMapping("/admin/categories/{id}")
    @RequireRole("ADMIN")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.ok();
    }
}
