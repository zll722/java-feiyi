package com.ich.controller;

import com.ich.common.Result;
import com.ich.dto.SysTagDTO;
import com.ich.entity.SysTag;
import com.ich.service.SysTagService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标签管理控制器
 */
@RestController
@RequestMapping("/api/admin/tags")
public class SysTagController {

    private final SysTagService sysTagService;

    public SysTagController(SysTagService sysTagService) {
        this.sysTagService = sysTagService;
    }

    @GetMapping("/list")
    public Result<List<SysTag>> listAllTags() {
        return Result.success(sysTagService.listAllTags());
    }

    @PostMapping
    public Result<Void> saveTag(@Validated @RequestBody SysTagDTO dto) {
        sysTagService.saveTag(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateTag(@PathVariable Long id, @Validated @RequestBody SysTagDTO dto) {
        sysTagService.updateTag(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        sysTagService.deleteTag(id);
        return Result.success();
    }
}
