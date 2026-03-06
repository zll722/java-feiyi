package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.InheritorArtworkQueryDTO;
import com.ich.service.InheritorArtworkService;
import com.ich.vo.InheritorArtworkVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/inheritor-artworks")
@RequiredArgsConstructor
public class AdminInheritorArtworkController {

    private final InheritorArtworkService inheritorArtworkService;

    @GetMapping("/page")
    public Result<PageResult<InheritorArtworkVO>> getArtworkPage(InheritorArtworkQueryDTO queryDTO) {
        return Result.success(inheritorArtworkService.getArtworkPage(queryDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteArtwork(@PathVariable Long id) {
        inheritorArtworkService.removeById(id);
        return Result.success();
    }
}
