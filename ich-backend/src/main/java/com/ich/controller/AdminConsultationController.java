package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.UcConsultationQueryDTO;
import com.ich.service.UcConsultationService;
import com.ich.vo.UcConsultationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/consultations")
@RequiredArgsConstructor
public class AdminConsultationController {

    private final UcConsultationService ucConsultationService;

    @GetMapping("/page")
    public Result<PageResult<UcConsultationVO>> getConsultationPage(UcConsultationQueryDTO queryDTO) {
        return Result.success(ucConsultationService.getConsultationPage(queryDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteConsultation(@PathVariable Long id) {
        ucConsultationService.removeById(id);
        return Result.success();
    }
}
