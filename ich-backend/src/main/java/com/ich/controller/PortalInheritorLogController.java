package com.ich.controller;

import com.ich.common.Result;
import com.ich.service.InheritorLogService;
import com.ich.vo.PortalInheritorLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PortalInheritorLogController {

    private final InheritorLogService inheritorLogService;

    @GetMapping("/api/portal/inheritors/{id}/logs")
    public Result<List<PortalInheritorLogVO>> listByInheritorId(@PathVariable Long id) {
        return Result.ok(inheritorLogService.listPublicLogsByInheritorId(id));
    }
}
