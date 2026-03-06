package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.UcCommentQueryDTO;
import com.ich.service.UcCommentService;
import com.ich.vo.UcCommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    private final UcCommentService ucCommentService;

    @GetMapping("/page")
    public Result<PageResult<UcCommentVO>> getCommentPage(UcCommentQueryDTO queryDTO) {
        return Result.success(ucCommentService.getCommentPage(queryDTO));
    }

    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        ucCommentService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        ucCommentService.removeById(id);
        return Result.success();
    }
}
