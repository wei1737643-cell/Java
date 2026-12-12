package com.example.labequipment.controller;

import com.example.labequipment.config.BusinessException;
import com.example.labequipment.entity.SysUser;
import com.example.labequipment.form.LoginForm;
import com.example.labequipment.security.AuthInterceptor;
import com.example.labequipment.security.UserContext;
import com.example.labequipment.service.UserService;
import com.example.labequipment.util.TeacherNameUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 登录页面
     */
    @GetMapping("/login")
    public String loginPage(HttpServletRequest request,
                            @RequestParam(value = "redirect", required = false) String redirect,
                            @RequestParam(value = "error", required = false) String error,
                            Model model) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(AuthInterceptor.SESSION_USER_KEY) != null) {
            SysUser user = (SysUser) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
            return user.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/user/dashboard";
        }

        LoginForm form = new LoginForm();
        form.setRedirect(redirect);
        model.addAttribute("loginForm", form);
        if (error != null) {
            model.addAttribute("errorMessage", error);
        }
        return "auth/login";
    }

    /**
     * 处理登录表单提交
     */
    @PostMapping("/do-login")
    public String doLogin(@Valid @ModelAttribute("loginForm") LoginForm form,
                          BindingResult bindingResult,
                          HttpServletRequest request,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }

        try {
            // 1. 业务认证
            SysUser user = userService.login(form.getUsername(), form.getPassword());

            // 2. 防范会话固定攻击 (Session Fixation): 销毁原 Session 并重新创建
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(AuthInterceptor.SESSION_USER_KEY, user);

            // 3. 决定目标重定向路径
            String targetWorkbench = user.isAdmin() ? "/admin/dashboard" : "/user/dashboard";
            if (form.getRedirect() != null && form.getRedirect().startsWith("/") && !form.getRedirect().contains("login")) {
                targetWorkbench = form.getRedirect();
            }

            // 4. 重定向至独立的“登录成功中转页”
            redirectAttributes.addFlashAttribute("loginSuccessUser", user);
            redirectAttributes.addFlashAttribute("targetWorkbench", targetWorkbench);
            return "redirect:/transition/login-success";

        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/login";
        }
    }

    /**
     * 退出登录
     */
    @GetMapping("/logout")
    public String logout(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirectAttributes.addFlashAttribute("logoutMessage", "您已安全退出系统");
        return "redirect:/login";
    }

    /**
     * 个人中心信息页
     */
    @GetMapping("/profile")
    public String profile(HttpServletRequest request, Model model) {
        SysUser user = UserContext.getUser();
        if (user == null) {
            return "redirect:/login";
        }
        // 重新获取最新信息
        SysUser latest = userService.getById(user.getUserId());
        model.addAttribute("user", latest);
        model.addAttribute("displayName", TeacherNameUtil.formatUserDisplayName(latest));
        return "auth/profile";
    }

    /**
     * 修改个人密码
     */
    @PostMapping("/profile/update-password")
    public String updatePassword(@RequestParam("oldPassword") String oldPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        SysUser user = UserContext.getUser();
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("pwdError", "两次输入的新密码不一致，请重新输入");
            return "redirect:/profile";
        }
        try {
            userService.updatePassword(user.getUserId(), oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("pwdSuccess", "密码修改成功，请牢记您的新密码");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("pwdError", ex.getMessage());
        }
        return "redirect:/profile";
    }
}
