package com.ich.controller;

import com.ich.common.Result;
import com.ich.entity.SysAnnouncement;
import com.ich.service.SysAnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portal/announcements")
@RequiredArgsConstructor
public class PortalAnnouncementController {

    private final SysAnnouncementService sysAnnouncementService;

    @GetMapping
    public Result<List<SysAnnouncement>> list() {
        return Result.ok(sysAnnouncementService.listPortalAnnouncements());
    }

    @GetMapping("/{id}")
    public Result<SysAnnouncement> detail(@PathVariable Long id) {
        return Result.ok(sysAnnouncementService.getPortalAnnouncementDetail(id));
    }
}
