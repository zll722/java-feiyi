package com.ich.controller;

import com.ich.common.Result;
import com.ich.service.impl.DashboardService;
import com.ich.vo.PortalHomeStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/home")
@RequiredArgsConstructor
public class PortalHomeController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public Result<PortalHomeStatsVO> stats() {
        return Result.ok(dashboardService.getPortalHomeStats());
    }
}
