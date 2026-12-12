package com.example.labequipment.security;

import java.lang.annotation.*;

/**
 * 接口与页面角色权限拦截注解
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    /**
     * 允许访问的角色名称: "ADMIN", "USER" 等
     */
    String[] value() default {};
}
