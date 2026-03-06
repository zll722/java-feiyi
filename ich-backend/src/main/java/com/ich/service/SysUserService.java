package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.SysUserQueryDTO;
import com.ich.dto.SysUserSaveDTO;
import com.ich.entity.SysUser;
import com.ich.vo.SysUserVO;

public interface SysUserService extends IService<SysUser> {
    
    PageResult<SysUserVO> getUserPage(SysUserQueryDTO queryDTO);

    void saveUser(SysUserSaveDTO saveDTO);

    void updateUser(Long id, SysUserSaveDTO saveDTO);

    void deleteUser(Long id);

    void updateStatus(Long id, Integer status);

    void resetPassword(Long id, String newPassword);
}
