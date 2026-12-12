package com.example.labequipment.controller;

import com.example.labequipment.dto.DashboardStatsDTO;
import com.example.labequipment.entity.SysUser;
import com.example.labequipment.security.RequireRole;
import com.example.labequipment.security.UserContext;
import com.example.labequipment.service.BorrowRecordService;
import com.example.labequipment.util.TeacherNameUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    /**
     * 根路径自动根据角色重定向到对应工作台
     */
    @GetMapping({"/", "/dashboard"})
    public String index() {
        SysUser user = UserContext.getUser();
        if (user == null) {
            return "redirect:/login";
        }
        return user.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/user/dashboard";
    }

    /**
     * 管理员工作台
     */
    @RequireRole("ADMIN")
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        SysUser user = UserContext.getUser();
        DashboardStatsDTO stats = borrowRecordService.getDashboardStats(user.getUserId(), true);
        model.addAttribute("stats", stats);
        model.addAttribute("displayName", TeacherNameUtil.formatUserDisplayName(user));
        return "dashboard/admin-dashboard";
    }

    /**
     * 普通师生工作台
     */
    @GetMapping("/user/dashboard")
    public String userDashboard(Model model) {
        SysUser user = UserContext.getUser();
        DashboardStatsDTO stats = borrowRecordService.getDashboardStats(user.getUserId(), false);
        model.addAttribute("stats", stats);
        model.addAttribute("displayName", TeacherNameUtil.formatUserDisplayName(user));
        return "dashboard/user-dashboard";
    }
}
