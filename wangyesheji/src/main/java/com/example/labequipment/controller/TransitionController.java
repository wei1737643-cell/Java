package com.example.labequipment.controller;

import com.example.labequipment.dto.OperationFeedbackDTO;
import com.example.labequipment.entity.SysUser;
import com.example.labequipment.security.UserContext;
import com.example.labequipment.util.TeacherNameUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 中转页面控制器 (登录成功中转页、操作反馈中转页)
 */
@Controller
@RequestMapping("/transition")
public class TransitionController {

    /**
     * 独立的登录成功中转页
     */
    @GetMapping("/login-success")
    public String loginSuccess(Model model) {
        SysUser user = (SysUser) model.getAttribute("loginSuccessUser");
        if (user == null) {
            user = UserContext.getUser();
        }
        if (user == null) {
            return "redirect:/login";
        }

        String targetWorkbench = (String) model.getAttribute("targetWorkbench");
        if (targetWorkbench == null || targetWorkbench.isEmpty()) {
            targetWorkbench = user.isAdmin() ? "/admin/dashboard" : "/user/dashboard";
        }

        model.addAttribute("user", user);
        model.addAttribute("displayName", TeacherNameUtil.formatUserDisplayName(user));
        model.addAttribute("targetWorkbench", targetWorkbench);
        model.addAttribute("countdownSeconds", 3);

        return "transition/login-success";
    }

    /**
     * 统一的操作反馈中转页
     */
    @GetMapping("/feedback")
    public String operationFeedback(Model model) {
        OperationFeedbackDTO feedback = (OperationFeedbackDTO) model.getAttribute("feedback");
        if (feedback == null) {
            // 刷新或者无上下文访问时默认返回设备列表
            feedback = OperationFeedbackDTO.success("系统提示", "当前无待确认的操作事务", "无", "/equipment/list");
            model.addAttribute("feedback", feedback);
        }
        return "transition/feedback";
    }
}
