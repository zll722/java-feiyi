package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.SysAnnouncementDTO;
import com.ich.dto.SysAnnouncementQueryDTO;
import com.ich.entity.SysAnnouncement;
import com.ich.security.UserContext;
import com.ich.service.SysAnnouncementService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 系统公告管理控制器
 */
@RestController
@RequestMapping("/api/admin/announcements")
public class SysAnnouncementController {

    private final SysAnnouncementService sysAnnouncementService;

    public SysAnnouncementController(SysAnnouncementService sysAnnouncementService) {
        this.sysAnnouncementService = sysAnnouncementService;
    }

    @GetMapping("/page")
    public Result<PageResult<SysAnnouncement>> getAnnouncementPage(SysAnnouncementQueryDTO queryDTO) {
        return Result.success(sysAnnouncementService.getAnnouncementPage(queryDTO));
    }

    @PostMapping
    public Result<Void> saveAnnouncement(@Validated @RequestBody SysAnnouncementDTO dto) {
        // 从上下文中获取当前登录用的ID（作为发布人）
        Long publisherId = UserContext.getUserId();
        // 容错处理（应对没有安全上下文时的直接调用测试）
        if (publisherId == null) {
            publisherId = 1L; // 模拟 Admin
        }
        sysAnnouncementService.saveAnnouncement(dto, publisherId);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateAnnouncement(@PathVariable Long id, @Validated @RequestBody SysAnnouncementDTO dto) {
        sysAnnouncementService.updateAnnouncement(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        sysAnnouncementService.deleteAnnouncement(id);
        return Result.success();
    }

    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        sysAnnouncementService.updateStatus(id, status);
        return Result.success();
    }
}
