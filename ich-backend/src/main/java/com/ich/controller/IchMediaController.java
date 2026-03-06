package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.AuditDTO;
import com.ich.dto.IchMediaQueryDTO;
import com.ich.dto.IchMediaSaveDTO;
import com.ich.security.RequireRole;
import com.ich.service.IchMediaService;
import com.ich.vo.IchMediaVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 非遗多媒体资料库控制器
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IchMediaController {

    private final IchMediaService mediaService;

    // ============================================================
    // 文件上传接口（需登录，不限角色）
    // ============================================================

    /**
     * 上传文件（通用，返回可访问 URL）
     * POST /api/media/upload?type=IMAGE|VIDEO|DOCUMENT
     *
     * <p>前端流程：先调用此接口获得 fileUrl，再调用 /api/media 保存元数据。
     */
    @PostMapping(value = "/media/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, String>> upload(
            @RequestPart("file") MultipartFile file,
            @RequestParam String type) {
        String url = mediaService.upload(file, type);
        return Result.ok(Map.of("fileUrl", url, "fileName", file.getOriginalFilename(),
                "fileSize", String.valueOf(file.getSize())));
    }

    // ============================================================
    // 资料元数据 CRUD（需登录）
    // ============================================================

    /** 保存资料元数据（新增） */
    @PostMapping("/media")
    public Result<Long> save(@RequestBody @Valid IchMediaSaveDTO dto) {
        return Result.ok(mediaService.save(dto));
    }

    /** 修改资料 */
    @PutMapping("/media/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody IchMediaSaveDTO dto) {
        dto.setId(id);
        mediaService.update(dto);
        return Result.ok();
    }

    /** 删除资料（逻辑删除） */
    @DeleteMapping("/media/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        mediaService.delete(id);
        return Result.ok();
    }

    /** 资料详情 */
    @GetMapping("/media/{id}")
    public Result<IchMediaVO> getById(@PathVariable Long id) {
        return Result.ok(mediaService.getById(id));
    }

    /** 分页查询（可按类型/项目/审核状态筛选） */
    @GetMapping("/media")
    public Result<PageResult<IchMediaVO>> pageQuery(IchMediaQueryDTO dto) {
        return Result.ok(mediaService.pageQuery(dto));
    }

    /** 传承人获取自己的媒体资料 */
    @GetMapping("/inheritor/media")
    @RequireRole("INHERITOR")
    public Result<PageResult<IchMediaVO>> getMyMedia(IchMediaQueryDTO dto) {
        dto.setUploaderId(com.ich.security.UserContext.getUserId());
        return Result.ok(mediaService.pageQuery(dto));
    }

    // ============================================================
    // 管理员审核接口
    // ============================================================

    /** 管理员审核资料 */
    @PostMapping("/admin/media/{id}/audit")
    @RequireRole("ADMIN")
    public Result<Void> audit(@PathVariable Long id, @RequestBody AuditDTO dto) {
        mediaService.audit(id, dto.getAuditStatus(), dto.getRemark());
        return Result.ok();
    }

    /** 管理员查询（可查 PENDING 状态的待审核资料） */
    @GetMapping("/admin/media")
    @RequireRole("ADMIN")
    public Result<PageResult<IchMediaVO>> adminPageQuery(IchMediaQueryDTO dto) {
        return Result.ok(mediaService.pageQuery(dto));
    }
}
