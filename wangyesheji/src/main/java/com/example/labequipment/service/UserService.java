package com.example.labequipment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labequipment.entity.SysUser;

public interface UserService extends IService<SysUser> {

    /**
     * 用户账号登录认证 (基于 MySQL 和 BCrypt 校验)
     */
    SysUser login(String username, String password);

    /**
     * 更新当前用户登录密码
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);
}
