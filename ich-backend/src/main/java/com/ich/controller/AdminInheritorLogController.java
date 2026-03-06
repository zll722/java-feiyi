package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.InheritorLogQueryDTO;
import com.ich.service.InheritorLogService;
import com.ich.vo.InheritorLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/inheritor-logs")
@RequiredArgsConstructor
public class AdminInheritorLogController {

    private final InheritorLogService inheritorLogService;

    @GetMapping("/page")
    public Result<PageResult<InheritorLogVO>> getLogPage(InheritorLogQueryDTO queryDTO) {
        return Result.success(inheritorLogService.getLogPage(queryDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteLog(@PathVariable Long id) {
        inheritorLogService.removeById(id);
        return Result.success();
    }
}
