package com.example.labequipment.security;

import com.example.labequipment.entity.SysUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * 全局认证与基于角色的权限拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_KEY = "SESSION_USER";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        SysUser user = session != null ? (SysUser) session.getAttribute(SESSION_USER_KEY) : null;

        // 获取角色拦截注解 (优先方法级别，次之类级别)
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        // 1. 如果没有登录
        if (user == null) {
            // 记录原始请求以便登录后重定向 (仅记录 GET 请求)
            String uri = request.getRequestURI();
            String query = request.getQueryString();
            String target = query != null ? uri + "?" + query : uri;
            response.sendRedirect(request.getContextPath() + "/login?redirect=" + java.net.URLEncoder.encode(target, "UTF-8"));
            return false;
        }

        // 2. 账号状态检查
        if (user.getEnabled() == null || user.getEnabled() == 0) {
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login?error=" + java.net.URLEncoder.encode("账号已被停用，请联系管理员", "UTF-8"));
            return false;
        }

        // 3. 角色权限检查
        if (requireRole != null && requireRole.value().length > 0) {
            boolean hasPermission = Arrays.asList(requireRole.value()).contains(user.getRole());
            if (!hasPermission) {
                // 无权限访问该角色专属页面
                response.sendRedirect(request.getContextPath() + "/error/403");
                return false;
            }
        }

        // 4. 将用户信息注入请求属性与上下文
        request.setAttribute("currentUser", user);
        UserContext.setUser(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
