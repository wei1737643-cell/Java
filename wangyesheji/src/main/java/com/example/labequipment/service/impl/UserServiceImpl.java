package com.example.labequipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labequipment.config.BusinessException;
import com.example.labequipment.entity.SysUser;
import com.example.labequipment.mapper.SysUserMapper;
import com.example.labequipment.security.PasswordEncoderUtil;
import com.example.labequipment.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    @Override
    public SysUser login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException("请输入登录账号", "/login");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new BusinessException("请输入登录密码", "/login");
        }

        // 1. 从 MySQL 中按账号查询
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username.trim());
        SysUser user = baseMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new BusinessException("登录失败：账号不存在，请检查后重新输入", "/login");
        }

        // 2. 检查账号是否启用
        if (user.getEnabled() == null || user.getEnabled() == 0) {
            throw new BusinessException("登录失败：该账号已被停用，请联系管理员处理", "/login");
        }

        // 3. BCrypt 比对密码
        if (!PasswordEncoderUtil.matches(password, user.getPasswordHash())) {
            throw new BusinessException("登录失败：账号或密码错误，请重新输入", "/login");
        }

        return user;
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!PasswordEncoderUtil.matches(oldPassword, user.getPasswordHash())) {
            throw new BusinessException("原密码不正确，请重新输入");
        }
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new BusinessException("新密码长度不能少于6位");
        }
        user.setPasswordHash(PasswordEncoderUtil.encode(newPassword.trim()));
        updateById(user);
    }
}
