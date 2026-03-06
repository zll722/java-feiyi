package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.UcCommentQueryDTO;
import com.ich.dto.UcCommentSaveDTO;
import com.ich.service.UcCommentService;
import com.ich.vo.UcCommentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 前台互动评论/评分 Controller
 */
@RestController
@RequiredArgsConstructor
public class PortalCommentController {

    private final UcCommentService commentService;

    /**
     * 免登录公开查询某内容的评论（例如非遗项目评论）
     * GET /api/portal/comments?targetType=PROJECT&targetId=1&current=1&size=10
     */
    @GetMapping("/api/portal/comments")
    public Result<PageResult<UcCommentVO>> getComments(UcCommentQueryDTO dto) {
        return Result.ok(commentService.getPublicCommentPage(dto));
    }

    /**
     * 登录用户提交评论（含评分）
     * POST /api/user/comments
     */
    @PostMapping("/api/user/comments")
    public Result<Void> postComment(@RequestBody @Valid UcCommentSaveDTO dto) {
        commentService.postComment(dto);
        return Result.ok();
    }
}
