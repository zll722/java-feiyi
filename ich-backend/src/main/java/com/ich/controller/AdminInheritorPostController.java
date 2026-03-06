package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.InheritorPostQueryDTO;
import com.ich.service.InheritorPostService;
import com.ich.vo.InheritorPostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/inheritor-posts")
@RequiredArgsConstructor
public class AdminInheritorPostController {

    private final InheritorPostService inheritorPostService;

    @GetMapping("/page")
    public Result<PageResult<InheritorPostVO>> getPostPage(InheritorPostQueryDTO queryDTO) {
        return Result.success(inheritorPostService.getPostPage(queryDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        inheritorPostService.removeById(id);
        return Result.success();
    }
}
