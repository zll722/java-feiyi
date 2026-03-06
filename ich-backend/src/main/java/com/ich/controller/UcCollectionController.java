package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.UcCollectionQueryDTO;
import com.ich.security.RequireRole;
import com.ich.service.UcCollectionService;
import com.ich.vo.UcCollectionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/collections")
@RequiredArgsConstructor
public class UcCollectionController {

    private final UcCollectionService collectionService;

    @GetMapping
    public Result<PageResult<UcCollectionVO>> myCollections(UcCollectionQueryDTO dto) {
        return Result.ok(collectionService.pageQueryMyCollections(dto));
    }

    @PostMapping("/{targetType}/{targetId}")
    public Result<Void> toggle(@PathVariable String targetType, @PathVariable Long targetId) {
        collectionService.toggleCollection(targetType, targetId);
        return Result.ok();
    }

    @GetMapping("/{targetType}/{targetId}/status")
    public Result<Boolean> isCollected(@PathVariable String targetType, @PathVariable Long targetId) {
        return Result.ok(collectionService.isCollected(targetType, targetId));
    }
}
