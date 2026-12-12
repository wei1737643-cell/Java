package com.example.labequipment.security;

import com.example.labequipment.entity.SysUser;

/**
 * 当前登录用户请求上下文 (ThreadLocal 存储)
 */
public class UserContext {

    private static final ThreadLocal<SysUser> USER_HOLDER = new ThreadLocal<>();

    public static void setUser(SysUser user) {
        USER_HOLDER.set(user);
    }

    public static SysUser getUser() {
        return USER_HOLDER.get();
    }

    public static Long getUserId() {
        SysUser user = USER_HOLDER.get();
        return user != null ? user.getUserId() : null;
    }

    public static void clear() {
        USER_HOLDER.remove();
    }
}
