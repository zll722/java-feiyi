package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.IchClueQueryDTO;
import com.ich.security.UserContext;
import com.ich.service.IchClueService;
import com.ich.vo.IchClueVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/ich-clues")
@RequiredArgsConstructor
public class AdminIchClueController {

    private final IchClueService ichClueService;

    @GetMapping("/page")
    public Result<PageResult<IchClueVO>> getCluePage(IchClueQueryDTO queryDTO) {
        return Result.success(ichClueService.getCluePage(queryDTO));
    }

    @PutMapping("/{id}/audit/{status}")
    public Result<Void> auditClue(@PathVariable Long id, 
                                  @PathVariable String status,
                                  @RequestParam(required = false) String remark) {
        Long adminId = UserContext.getUserId();
        ichClueService.auditClue(id, status, remark, adminId);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteClue(@PathVariable Long id) {
        ichClueService.removeById(id);
        return Result.success();
    }
}
