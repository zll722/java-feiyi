package com.ich.controller;

import com.ich.common.Result;
import com.ich.dto.LineageSaveDTO;
import com.ich.service.InheritorLineageService;
import com.ich.vo.LineageTreeVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 传承谱系管理控制器
 */
@RestController
@RequestMapping("/api/admin/lineage")
public class InheritorLineageController {

    private final InheritorLineageService inheritorLineageService;

    public InheritorLineageController(InheritorLineageService inheritorLineageService) {
        this.inheritorLineageService = inheritorLineageService;
    }

    @GetMapping("/tree/{projectId}")
    public Result<List<LineageTreeVO>> getProjectLineageTree(@PathVariable Long projectId) {
        return Result.success(inheritorLineageService.getProjectLineageTree(projectId));
    }

    @PostMapping
    public Result<Void> saveLineage(@Validated @RequestBody LineageSaveDTO dto) {
        inheritorLineageService.saveLineage(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateLineage(@PathVariable Long id, @Validated @RequestBody LineageSaveDTO dto) {
        inheritorLineageService.updateLineage(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteLineage(@PathVariable Long id) {
        inheritorLineageService.deleteLineage(id);
        return Result.success();
    }
}
