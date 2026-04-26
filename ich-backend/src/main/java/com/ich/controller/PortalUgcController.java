package com.ich.controller;

import com.ich.common.Result;
import com.ich.dto.UcUgcSubmitDTO;
import com.ich.security.RequireRole;
import com.ich.security.UserContext;
import com.ich.service.UcUgcContentService;
import com.ich.vo.UcUgcContentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PortalUgcController {

    private final UcUgcContentService ugcContentService;

    @PostMapping("/api/user/ugc")
    @RequireRole("USER")
    public Result<Long> submit(@Valid @RequestBody UcUgcSubmitDTO dto) {
        return Result.ok(ugcContentService.submit(dto, UserContext.getUserId()));
    }

    @GetMapping("/api/portal/projects/{projectId}/ugc")
    public Result<List<UcUgcContentVO>> listByProjectId(@PathVariable Long projectId) {
        return Result.ok(ugcContentService.listPublicByProjectId(projectId));
    }
}
