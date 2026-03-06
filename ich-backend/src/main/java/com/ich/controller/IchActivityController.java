package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.IchActivityQueryDTO;
import com.ich.dto.IchActivitySaveDTO;
import com.ich.security.RequireRole;
import com.ich.service.IchActivityService;
import com.ich.vo.IchActivityVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 非遗活动控制器
 *
 * <p>URL 分区：
 * <ul>
 *   <li>/api/portal/activities/**  — 前台公开</li>
 *   <li>/api/admin/activities/**   — 管理后台（ADMIN）</li>
 * </ul>
 */
@RestController
@RequiredArgsConstructor
public class IchActivityController {

    private final IchActivityService activityService;

    // ============================================================
    // 前台公开接口（仅返回 PUBLISHED 状态）
    // ============================================================

    @GetMapping("/api/portal/activities")
    public Result<PageResult<IchActivityVO>> portalList(IchActivityQueryDTO dto) {
        return Result.ok(activityService.pageQuery(dto, true));
    }

    @GetMapping("/api/portal/activities/{id}")
    public Result<IchActivityVO> portalDetail(@PathVariable Long id) {
        return Result.ok(activityService.getDetail(id));
    }

    // ============================================================
    // 后台管理接口 — ADMIN 角色
    // ============================================================

    /**
     * 管理员分页查询活动（全状态）
     */
    @GetMapping("/api/admin/activities")
    @RequireRole("ADMIN")
    public Result<PageResult<IchActivityVO>> adminList(IchActivityQueryDTO dto) {
        return Result.ok(activityService.pageQuery(dto, false));
    }

    @GetMapping("/api/admin/activities/{id}")
    @RequireRole("ADMIN")
    public Result<IchActivityVO> adminDetail(@PathVariable Long id) {
        return Result.ok(activityService.getDetail(id));
    }

    /**
     * 发布活动（直接设置为 PUBLISHED 状态）
     * POST /api/admin/activities
     */
    @PostMapping("/api/admin/activities")
    @RequireRole("ADMIN")
    public Result<Long> publish(@RequestBody @Valid IchActivitySaveDTO dto) {
        return Result.ok(activityService.publish(dto));
    }

    /**
     * 修改活动
     * PUT /api/admin/activities/{id}
     */
    @PutMapping("/api/admin/activities/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Long id,
                               @RequestBody @Valid IchActivitySaveDTO dto) {
        dto.setId(id);
        activityService.update(dto);
        return Result.ok();
    }

    /**
     * 下架活动（置为 CANCELLED）
     * POST /api/admin/activities/{id}/cancel
     */
    @PostMapping("/api/admin/activities/{id}/cancel")
    @RequireRole("ADMIN")
    public Result<Void> cancel(@PathVariable Long id) {
        activityService.cancel(id);
        return Result.ok();
    }

    /**
     * 标记活动结束（置为 FINISHED）
     * POST /api/admin/activities/{id}/finish
     */
    @PostMapping("/api/admin/activities/{id}/finish")
    @RequireRole("ADMIN")
    public Result<Void> finish(@PathVariable Long id) {
        activityService.finish(id);
        return Result.ok();
    }
}
