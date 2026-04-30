package com.construction.safety.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.construction.safety.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    
    SysUser login(String username, String password);
    
    String generateToken(SysUser user);
}
