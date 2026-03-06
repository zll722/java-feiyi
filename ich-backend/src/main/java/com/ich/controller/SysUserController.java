package com.ich.controller;

import com.ich.common.PageResult;
import com.ich.common.Result;
import com.ich.dto.SysUserQueryDTO;
import com.ich.dto.SysUserSaveDTO;
import com.ich.service.SysUserService;
import com.ich.vo.SysUserVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 系统用户管理控制器
 */
@RestController
@RequestMapping("/api/admin/users")
public class SysUserController {

    private final SysUserService sysUserService;

    public SysUserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @GetMapping("/page")
    public Result<PageResult<SysUserVO>> getUserPage(SysUserQueryDTO queryDTO) {
        PageResult<SysUserVO> page = sysUserService.getUserPage(queryDTO);
        return Result.success(page);
    }

    @PostMapping
    public Result<Void> saveUser(@Validated @RequestBody SysUserSaveDTO saveDTO) {
        sysUserService.saveUser(saveDTO);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @Validated @RequestBody SysUserSaveDTO saveDTO) {
        sysUserService.updateUser(id, saveDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        sysUserService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam(defaultValue = "123456") String newPassword) {
        sysUserService.resetPassword(id, newPassword);
        return Result.success();
    }
}
