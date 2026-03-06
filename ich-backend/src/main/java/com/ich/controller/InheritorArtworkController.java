package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.InheritorArtworkQueryDTO;
import com.ich.dto.InheritorArtworkSaveDTO;
import com.ich.entity.InheritorProfile;
import com.ich.security.RequireRole;
import com.ich.security.UserContext;
import com.ich.service.InheritorArtworkService;
import com.ich.service.InheritorService;
import com.ich.vo.InheritorArtworkVO;
import com.ich.common.ResultCode;
import com.ich.exception.BusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inheritor/artworks")
@RequiredArgsConstructor
public class InheritorArtworkController {

    private final InheritorArtworkService inheritorArtworkService;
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
    public Result<PageResult<InheritorArtworkVO>> getMyArtworks(InheritorArtworkQueryDTO queryDTO) {
        queryDTO.setInheritorId(getMyInheritorId());
        return Result.ok(inheritorArtworkService.getArtworkPage(queryDTO));
    }

    @GetMapping("/{id}")
    @RequireRole("INHERITOR")
    public Result<InheritorArtworkVO> getArtworkDetail(@PathVariable Long id) {
        return Result.ok(inheritorArtworkService.getArtworkDetail(id, getMyInheritorId()));
    }

    @PostMapping
    @RequireRole("INHERITOR")
    public Result<Void> createArtwork(@Valid @RequestBody InheritorArtworkSaveDTO dto) {
        inheritorArtworkService.saveArtwork(dto, getMyInheritorId());
        return Result.ok();
    }

    @PutMapping("/{id}")
    @RequireRole("INHERITOR")
    public Result<Void> updateArtwork(@PathVariable Long id, @Valid @RequestBody InheritorArtworkSaveDTO dto) {
        dto.setId(id);
        inheritorArtworkService.updateArtwork(dto, getMyInheritorId());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("INHERITOR")
    public Result<Void> deleteArtwork(@PathVariable Long id) {
        inheritorArtworkService.deleteArtwork(id, getMyInheritorId());
        return Result.ok();
    }
}
