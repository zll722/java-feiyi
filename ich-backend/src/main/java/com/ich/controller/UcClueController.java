package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.IchClueQueryDTO;
import com.ich.dto.IchClueSaveDTO;
import com.ich.service.IchClueService;
import com.ich.vo.IchClueVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/clues")
@RequiredArgsConstructor
public class UcClueController {

    private final IchClueService clueService;

    @GetMapping
    public Result<PageResult<IchClueVO>> myClues(IchClueQueryDTO dto) {
        return Result.ok(clueService.getMyCluePage(dto));
    }

    @PostMapping
    public Result<Void> submitClue(@RequestBody IchClueSaveDTO dto) {
        clueService.submitClue(dto);
        return Result.ok(); // ok instead of success for consistency with other uc apis
    }
}
