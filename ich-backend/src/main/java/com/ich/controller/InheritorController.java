package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.*;
import com.ich.security.RequireRole;
import com.ich.service.InheritorService;
import com.ich.vo.InheritorProfileVO;
import com.ich.vo.LineageTreeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 传承人与传承谱系控制器
 *
 * <p>URL 分区：
 * <ul>
 *   <li>/api/portal/inheritors/**  — 公开接口</li>
 *   <li>/api/portal/lineage/**     — 谱系公开接口</li>
 *   <li>/api/admin/inheritors/**   — 管理员后台</li>
 *   <li>/api/inheritor/profile     — 传承人自助管理</li>
 * </ul>
 */
@RestController
@RequiredArgsConstructor
public class InheritorController {

    private final InheritorService inheritorService;

    // ============================================================
    // 前台公开接口（无需 Token）
    // ============================================================

    /** 传承人列表（仅 APPROVED） */
    @GetMapping("/api/portal/inheritors")
    public Result<PageResult<InheritorProfileVO>> portalList(InheritorProfileQueryDTO dto) {
        return Result.ok(inheritorService.pageQuery(dto, true));
    }

    /** 传承人详情 */
    @GetMapping("/api/portal/inheritors/{id}/profile")
    public Result<InheritorProfileVO> portalProfile(@PathVariable Long id) {
        return Result.ok(inheritorService.getProfile(id));
    }

    /**
     * 获取非遗项目的传承谱系树（公开接口，供 ECharts 渲染）
     * GET /api/portal/lineage/tree?projectId=1
     */
    @GetMapping("/api/portal/lineage/tree")
    public Result<List<LineageTreeVO>> lineageTree(@RequestParam Long projectId) {
        return Result.ok(inheritorService.getLineageTree(projectId));
    }

    // ============================================================
    // 后台管理接口 — ADMIN 角色
    // ============================================================

    /** 后台传承人列表 */
    @GetMapping("/api/admin/inheritors")
    @RequireRole("ADMIN")
    public Result<PageResult<InheritorProfileVO>> adminList(InheritorProfileQueryDTO dto) {
        return Result.ok(inheritorService.pageQuery(dto, false));
    }

    /** 后台传承人详情 */
    @GetMapping("/api/admin/inheritors/{id}")
    @RequireRole("ADMIN")
    public Result<InheritorProfileVO> adminDetail(@PathVariable Long id) {
        return Result.ok(inheritorService.getProfile(id));
    }

    /** 管理员创建传承人档案 */
    @PostMapping("/api/admin/inheritors")
    @RequireRole("ADMIN")
    public Result<Long> adminCreate(@RequestBody InheritorProfileSaveDTO dto) {
        return Result.ok(inheritorService.save(dto));
    }

    /** 管理员修改传承人档案 */
    @PutMapping("/api/admin/inheritors/{id}")
    @RequireRole("ADMIN")
    public Result<Void> adminUpdate(@PathVariable Long id,
                                    @RequestBody InheritorProfileSaveDTO dto) {
        dto.setId(id);
        inheritorService.update(dto);
        return Result.ok();
    }

    /** 管理员删除传承人档案 */
    @DeleteMapping("/api/admin/inheritors/{id}")
    @RequireRole("ADMIN")
    public Result<Void> adminDelete(@PathVariable Long id) {
        inheritorService.delete(id);
        return Result.ok();
    }

    /** 管理员审核传承人入驻申请 */
    @PostMapping("/api/admin/inheritors/{id}/audit")
    @RequireRole("ADMIN")
    public Result<Void> adminAudit(@PathVariable Long id,
                                   @RequestBody AuditDTO dto) {
        inheritorService.audit(id, dto.getAuditStatus(), dto.getRemark());
        return Result.ok();
    }


    // ============================================================
    // 传承人自助接口 — INHERITOR 角色
    // ============================================================

    /** 获取本人的档案 */
    @GetMapping("/api/inheritor/profile/me")
    public Result<InheritorProfileVO> getMyProfile() {
        Long userId = com.ich.security.UserContext.getUserId();
        com.ich.entity.InheritorProfile profile = inheritorService.getByUserId(userId);
        if (profile == null) {
            return Result.ok(); // 可以为空，表示未创建
        }
        return Result.ok(inheritorService.getProfile(profile.getId()));
    }

    /** 完善/更新自己的档案 */
    @PutMapping("/api/inheritor/profile")
    @RequireRole("INHERITOR")
    public Result<Void> updateMyProfile(@RequestBody InheritorProfileSaveDTO dto) {
        Long userId = com.ich.security.UserContext.getUserId();
        com.ich.entity.InheritorProfile profile = inheritorService.getByUserId(userId);
        if (profile == null) {
            throw new com.ich.exception.BusinessException(com.ich.common.ResultCode.NOT_FOUND.getCode(), "传承人档案不存在");
        }
        dto.setId(profile.getId());
        inheritorService.update(dto);
        return Result.ok();
    }

    /** 普通用户申请成为传承人 */
    @PostMapping("/api/inheritor/profile/apply")
    public Result<Void> applyForInheritor(@RequestBody InheritorProfileSaveDTO dto) {
        Long userId = com.ich.security.UserContext.getUserId();
        com.ich.entity.InheritorProfile exist = inheritorService.getByUserId(userId);
        if (exist != null) {
            throw new com.ich.exception.BusinessException("您已经提交过入驻申请");
        }
        inheritorService.save(dto);
        return Result.ok();
    }
}
