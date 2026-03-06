package com.ich.controller;

import com.ich.common.Result;
import com.ich.dto.UserProfileUpdateDTO;
import com.ich.dto.UserPasswordUpdateDTO;
import com.ich.entity.SysUser;
import com.ich.mapper.SysUserMapper;
import com.ich.security.UserContext;
import com.ich.exception.BusinessException;
import com.ich.common.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/profile")
@RequiredArgsConstructor
public class UcProfileController {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @PutMapping("/info")
    public Result<Void> updateProfileInfo(@RequestBody UserProfileUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        SysUser user = new SysUser();
        user.setId(userId);
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAvatar(dto.getAvatar());
        sysUserMapper.updateById(user);
        return Result.ok();
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@Validated @RequestBody UserPasswordUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "原密码错误");
        }
        
        SysUser updateData = new SysUser();
        updateData.setId(userId);
        updateData.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.updateById(updateData);
        
        return Result.ok();
    }
}
