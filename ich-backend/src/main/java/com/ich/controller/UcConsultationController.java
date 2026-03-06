package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.security.RequireRole;
import com.ich.service.UcConsultationService;
import com.ich.dto.UcConsultationSubmitDTO;
import com.ich.vo.UcConsultationVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/consultations")
@RequiredArgsConstructor
public class UcConsultationController {

    private final UcConsultationService ucConsultationService;

    @PostMapping
    @RequireRole("USER")
    public Result<Void> submitConsultation(@Valid @RequestBody UcConsultationSubmitDTO dto) {
        ucConsultationService.submitConsultation(dto.getInheritorId(), dto.getQuestion());
        return Result.ok();
    }

    /**
     * 普通用户查看自己的咨询记录（含传承人回复）
     */
    @GetMapping("/mine")
    @RequireRole("USER")
    public Result<PageResult<UcConsultationVO>> getMyConsultations(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(ucConsultationService.getMyConsultations(current, size));
    }
}

