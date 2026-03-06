package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.UcConsultationQueryDTO;
import com.ich.dto.UcConsultationReplyDTO;
import com.ich.entity.InheritorProfile;
import com.ich.security.RequireRole;
import com.ich.security.UserContext;
import com.ich.service.InheritorService;
import com.ich.service.UcConsultationService;
import com.ich.vo.UcConsultationVO;
import com.ich.common.ResultCode;
import com.ich.exception.BusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inheritor/consultations")
@RequiredArgsConstructor
public class InheritorConsultationController {

    private final UcConsultationService ucConsultationService;
    private final InheritorService inheritorService;

    private Long getMyInheritorId() {
        Long userId = UserContext.getUserId();
        InheritorProfile profile = inheritorService.getByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "该账号尚未完成传承人入驻");
        }
        return profile.getId();
    }

    @GetMapping("/page")
    @RequireRole("INHERITOR")
    public Result<PageResult<UcConsultationVO>> getMyConsultations(UcConsultationQueryDTO queryDTO) {
        queryDTO.setInheritorId(getMyInheritorId());
        return Result.ok(ucConsultationService.getConsultationPage(queryDTO));
    }

    @PostMapping("/{id}/reply")
    @RequireRole("INHERITOR")
    public Result<Void> replyConsultation(@PathVariable Long id, @Valid @RequestBody UcConsultationReplyDTO dto) {
        ucConsultationService.replyConsultation(id, getMyInheritorId(), dto.getAnswer());
        return Result.ok();
    }
}
