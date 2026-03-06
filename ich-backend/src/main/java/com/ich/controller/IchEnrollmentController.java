package com.ich.controller;

import com.ich.common.Result;
import com.ich.dto.AuditDTO;
import com.ich.dto.EnrollmentDTO;
import com.ich.security.RequireRole;
import com.ich.service.IchEnrollmentService;
import com.ich.vo.EnrollmentVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * 活动报名控制器
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IchEnrollmentController {

    private final IchEnrollmentService enrollmentService;

    // ============================================================
    // 用户报名接口（需登录，不限角色）
    // ============================================================

    /**
     * 用户报名活动（含防超卖校验）
     * POST /api/enrollments
     */
    @PostMapping("/enrollments")
    public Result<Long> enroll(@RequestBody @Valid EnrollmentDTO dto) {
        return Result.ok(enrollmentService.enroll(dto));
    }

    /**
     * 取消报名
     * POST /api/enrollments/{id}/cancel
     */
    @PostMapping("/enrollments/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        enrollmentService.cancel(id);
        return Result.ok();
    }

    /**
     * 查询当前用户的报名记录列表
     * GET /api/enrollments/mine
     */
    @GetMapping("/enrollments/mine")
    public Result<List<EnrollmentVO>> listMine() {
        return Result.ok(enrollmentService.listMine());
    }

    // ============================================================
    // 管理员接口
    // ============================================================

    /**
     * 查询某活动的报名名单
     * GET /api/admin/activities/{activityId}/enrollments
     */
    @GetMapping("/admin/activities/{activityId}/enrollments")
    @RequireRole("ADMIN")
    public Result<List<EnrollmentVO>> listByActivity(
            @PathVariable Long   activityId,
            @RequestParam(required = false) String status) {
        return Result.ok(enrollmentService.listByActivity(activityId, status));
    }

    /**
     * 审核报名记录
     * POST /api/admin/enrollments/{id}/audit
     */
    @PostMapping("/admin/enrollments/{id}/audit")
    @RequireRole("ADMIN")
    public Result<Void> audit(@PathVariable Long id, @RequestBody AuditDTO dto) {
        enrollmentService.audit(id, dto.getAuditStatus());
        return Result.ok();
    }

    /**
     * 签到接口（管理员/传承人操作）
     * POST /api/admin/enrollments/{id}/check-in
     */
    @PostMapping("/admin/enrollments/{id}/check-in")
    @RequireRole({"ADMIN", "INHERITOR"})
    public Result<Void> checkIn(@PathVariable Long id) {
        enrollmentService.checkIn(id);
        return Result.ok();
    }

    /**
     * 导出报名名单为 Excel
     * GET /api/admin/activities/{activityId}/enrollments/export
     *
     * <p>TODO：EasyExcel 集成后完善响应头与内容（当前返回 200 空响应）
     */
    @GetMapping("/admin/activities/{activityId}/enrollments/export")
    @RequireRole("ADMIN")
    public void exportExcel(@PathVariable Long activityId,
                            HttpServletResponse response) throws IOException {
        byte[] data = enrollmentService.exportEnrollmentExcel(activityId);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                "attachment; filename=enrollment-" + activityId + ".xlsx");
        response.getOutputStream().write(data);
    }
}
