package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.AuditDTO;
import com.ich.dto.IchProjectQueryDTO;
import com.ich.dto.IchProjectSaveDTO;
import com.ich.security.RequireRole;
import com.ich.service.IchProjectService;
import com.ich.vo.IchProjectDetailVO;
import com.ich.vo.IchProjectVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 非遗项目控制器
 *
 * <p>URL 设计：
 * <ul>
 *   <li>/api/portal/projects/**  — 前台公开接口（白名单，无需 Token）</li>
 *   <li>/api/admin/projects/**   — 后台管理接口（需要 ADMIN 角色）</li>
 *   <li>/api/inheritor/projects/** — 传承人接口（需要 INHERITOR 角色）</li>
 * </ul>
 */
@RestController
@RequiredArgsConstructor
public class IchProjectController {

    private final IchProjectService projectService;

    // ============================================================
    // 前台公开接口（门户展示）
    // ============================================================

    /**
     * 前台分页查询（只返回已审核通过的项目）
     * GET /api/portal/projects?name=&categoryId=&levelCode=&regionCode=&protectStatus=&current=&size=
     */
    @GetMapping("/api/portal/projects")
    public Result<PageResult<IchProjectVO>> portalList(IchProjectQueryDTO dto) {
        return Result.ok(projectService.pageQuery(dto, true));
    }

    /**
     * 前台项目详情（只返回已审核通过的项目详情）
     * GET /api/portal/projects/{id}
     */
    @GetMapping("/api/portal/projects/{id}")
    public Result<IchProjectDetailVO> portalDetail(@PathVariable Long id) {
        return Result.ok(projectService.getDetail(id, true));
    }

    // ============================================================
    // 后台管理接口 — 需要 ADMIN 角色
    // ============================================================

    /**
     * 后台分页查询（可查所有审核状态）
     * GET /api/admin/projects
     */
    @GetMapping("/api/admin/projects")
    @RequireRole("ADMIN")
    public Result<PageResult<IchProjectVO>> adminList(IchProjectQueryDTO dto) {
        return Result.ok(projectService.pageQuery(dto, false));
    }

    /**
     * 后台项目详情
     * GET /api/admin/projects/{id}
     */
    @GetMapping("/api/admin/projects/{id}")
    @RequireRole("ADMIN")
    public Result<IchProjectDetailVO> adminDetail(@PathVariable Long id) {
        return Result.ok(projectService.getDetail(id, false));
    }

    /**
     * 管理员新增项目（直接通过审核）
     * POST /api/admin/projects
     */
    @PostMapping("/api/admin/projects")
    @RequireRole("ADMIN")
    public Result<Long> adminCreate(@RequestBody @Valid IchProjectSaveDTO dto) {
        return Result.ok(projectService.save(dto));
    }

    /**
     * 管理员修改项目
     * PUT /api/admin/projects/{id}
     */
    @PutMapping("/api/admin/projects/{id}")
    @RequireRole("ADMIN")
    public Result<Void> adminUpdate(@PathVariable Long id,
                                    @RequestBody @Valid IchProjectSaveDTO dto) {
        dto.setId(id);
        projectService.update(dto);
        return Result.ok();
    }

    /**
     * 管理员删除项目
     * DELETE /api/admin/projects/{id}
     */
    @DeleteMapping("/api/admin/projects/{id}")
    @RequireRole("ADMIN")
    public Result<Void> adminDelete(@PathVariable Long id) {
        projectService.delete(id);
        return Result.ok();
    }

    /**
     * 管理员审核项目（通过 / 驳回）
     * POST /api/admin/projects/{id}/audit
     */
    @PostMapping("/api/admin/projects/{id}/audit")
    @RequireRole("ADMIN")
    public Result<Void> adminAudit(@PathVariable Long id,
                                   @RequestBody AuditDTO dto) {
        projectService.audit(id, dto.getAuditStatus(), dto.getRemark());
        return Result.ok();
    }

    // ============================================================
    // 传承人接口 — 需要 INHERITOR 角色（提交待审核项目）
    // ============================================================

    /**
     * 传承人提交非遗项目（进入审核流程）
     * POST /api/inheritor/projects
     */
    @PostMapping("/api/inheritor/projects")
    @RequireRole({"INHERITOR", "ADMIN"})
    public Result<Long> inheritorCreate(@RequestBody @Valid IchProjectSaveDTO dto) {
        return Result.ok(projectService.save(dto));
    }

    /**
     * 传承人修改自己的项目（重新进入审核）
     * PUT /api/inheritor/projects/{id}
     */
    @PutMapping("/api/inheritor/projects/{id}")
    @RequireRole({"INHERITOR", "ADMIN"})
    public Result<Void> inheritorUpdate(@PathVariable Long id,
                                        @RequestBody @Valid IchProjectSaveDTO dto) {
        dto.setId(id);
        projectService.update(dto);
        return Result.ok();
    }
}
