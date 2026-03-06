package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.InheritorLogQueryDTO;
import com.ich.dto.InheritorLogSaveDTO;
import com.ich.entity.InheritorProfile;
import com.ich.security.RequireRole;
import com.ich.security.UserContext;
import com.ich.service.InheritorLogService;
import com.ich.service.InheritorService;
import com.ich.vo.InheritorLogVO;
import com.ich.common.ResultCode;
import com.ich.exception.BusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inheritor/logs")
@RequiredArgsConstructor
public class InheritorLogController {

    private final InheritorLogService inheritorLogService;
    private final InheritorService inheritorService;

    private Long getMyInheritorId() {
        Long userId = UserContext.getUserId();
        InheritorProfile profile = inheritorService.getByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "该账号尚未完成传承人入驻");
        }
        return profile.getId();
    }

    @GetMapping("/page")
    @RequireRole("INHERITOR")
    public Result<PageResult<InheritorLogVO>> getMyLogs(InheritorLogQueryDTO queryDTO) {
        queryDTO.setInheritorId(getMyInheritorId());
        return Result.ok(inheritorLogService.getLogPage(queryDTO));
    }

    @GetMapping("/{id}")
    @RequireRole("INHERITOR")
    public Result<InheritorLogVO> getLogDetail(@PathVariable Long id) {
        return Result.ok(inheritorLogService.getLogDetail(id, getMyInheritorId()));
    }

    @PostMapping
    @RequireRole("INHERITOR")
    public Result<Void> createLog(@Valid @RequestBody InheritorLogSaveDTO dto) {
        inheritorLogService.saveLog(dto, getMyInheritorId());
        return Result.ok();
    }

    @PutMapping("/{id}")
    @RequireRole("INHERITOR")
    public Result<Void> updateLog(@PathVariable Long id, @Valid @RequestBody InheritorLogSaveDTO dto) {
        dto.setId(id);
        inheritorLogService.updateLog(dto, getMyInheritorId());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("INHERITOR")
    public Result<Void> deleteLog(@PathVariable Long id) {
        inheritorLogService.deleteLog(id, getMyInheritorId());
        return Result.ok();
    }
}
