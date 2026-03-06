package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.UcUgcContentQueryDTO;
import com.ich.service.UcUgcContentService;
import com.ich.vo.UcUgcContentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/ugc")
@RequiredArgsConstructor
public class AdminUgcController {

    private final UcUgcContentService ucUgcContentService;

    @GetMapping("/page")
    public Result<PageResult<UcUgcContentVO>> getUgcPage(UcUgcContentQueryDTO queryDTO) {
        return Result.success(ucUgcContentService.getUgcPage(queryDTO));
    }

    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        ucUgcContentService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteUgc(@PathVariable Long id) {
        ucUgcContentService.removeById(id);
        return Result.success();
    }
}
