package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.dto.SysUserQueryDTO;
import com.ich.dto.SysUserSaveDTO;
import com.ich.entity.SysUser;
import com.ich.mapper.SysUserMapper;
import com.ich.service.SysUserService;
import com.ich.vo.SysUserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final PasswordEncoder passwordEncoder;

    public SysUserServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PageResult<SysUserVO> getUserPage(SysUserQueryDTO queryDTO) {
        Page<SysUser> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.like(StrUtil.isNotBlank(queryDTO.getUsername()), SysUser::getUsername, queryDTO.getUsername())
               .eq(StrUtil.isNotBlank(queryDTO.getPhone()), SysUser::getPhone, queryDTO.getPhone())
               .eq(StrUtil.isNotBlank(queryDTO.getRole()), SysUser::getRole, queryDTO.getRole())
               .eq(queryDTO.getStatus() != null, SysUser::getStatus, queryDTO.getStatus())
               .orderByDesc(SysUser::getCreateTime);

        Page<SysUser> sysUserPage = this.page(page, wrapper);
        
        List<SysUserVO> voList = sysUserPage.getRecords().stream()
                .map(user -> BeanUtil.copyProperties(user, SysUserVO.class))
                .collect(Collectors.toList());

        return new PageResult<>(sysUserPage.getTotal(), voList);
    }

    @Override
    public void saveUser(SysUserSaveDTO saveDTO) {
        SysUser sysUser = BeanUtil.copyProperties(saveDTO, SysUser.class);
        // Default password if not provided
        if (StrUtil.isBlank(sysUser.getPassword())) {
            sysUser.setPassword(passwordEncoder.encode("123456"));
        } else {
            sysUser.setPassword(passwordEncoder.encode(sysUser.getPassword()));
        }
        if (sysUser.getStatus() == null) {
            sysUser.setStatus(1);
        }
        this.save(sysUser);
    }

    @Override
    public void updateUser(Long id, SysUserSaveDTO saveDTO) {
        SysUser sysUser = BeanUtil.copyProperties(saveDTO, SysUser.class);
        sysUser.setId(id);
        if (StrUtil.isNotBlank(sysUser.getPassword())) {
            sysUser.setPassword(passwordEncoder.encode(sysUser.getPassword()));
        } else {
            sysUser.setPassword(null); // Do not update password if blank
        }
        this.updateById(sysUser);
    }

    @Override
    public void deleteUser(Long id) {
        this.removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysUser sysUser = new SysUser();
        sysUser.setId(id);
        sysUser.setStatus(status);
        this.updateById(sysUser);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        SysUser sysUser = new SysUser();
        sysUser.setId(id);
        sysUser.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(sysUser);
    }
}
