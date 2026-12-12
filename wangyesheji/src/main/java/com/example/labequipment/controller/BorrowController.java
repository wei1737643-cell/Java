package com.example.labequipment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.labequipment.dto.OperationFeedbackDTO;
import com.example.labequipment.entity.EquipmentBorrowRecord;
import com.example.labequipment.entity.LabEquipment;
import com.example.labequipment.entity.SysUser;
import com.example.labequipment.form.BorrowForm;
import com.example.labequipment.security.RequireRole;
import com.example.labequipment.security.UserContext;
import com.example.labequipment.service.BorrowRecordService;
import com.example.labequipment.service.LabEquipmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/borrow")
public class BorrowController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @Autowired
    private LabEquipmentService equipmentService;

    /**
     * 提交设备借用申请
     */
    @PostMapping("/apply")
    public String applyBorrow(@Valid @ModelAttribute("borrowForm") BorrowForm form,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        SysUser user = UserContext.getUser();

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("borrowError", bindingResult.getFieldError().getDefaultMessage());
            return "redirect:/equipment/detail/" + form.getEqId();
        }

        LabEquipment eq = equipmentService.getById(form.getEqId());
        String eqName = eq != null ? eq.getEqName() : "设备#" + form.getEqId();

        borrowRecordService.borrowEquipment(
                form.getEqId(),
                user.getUserId(),
                form.getBorrowReason(),
                form.getExpectedReturnTime()
        );

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "设备借用成功",
                "您已成功借用设备【" + eqName + "】，系统已自动生成借用流水并更新设备状态为【借出】。",
                eqName,
                "/borrow/my-records"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }

    /**
     * 归还设备
     */
    @PostMapping("/return/{recordId}")
    public String returnEquipment(@PathVariable("recordId") Long recordId,
                                  RedirectAttributes redirectAttributes) {
        SysUser user = UserContext.getUser();
        EquipmentBorrowRecord record = borrowRecordService.getById(recordId);
        LabEquipment eq = record != null ? equipmentService.getById(record.getEqId()) : null;
        String eqName = eq != null ? eq.getEqName() : "设备流水#" + recordId;

        borrowRecordService.returnEquipment(recordId, user.getUserId(), user.isAdmin());

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "设备归还成功",
                "设备【" + eqName + "】已成功确认归还验收，设备状态已恢复为【空闲】，借用流水已闭环。",
                eqName,
                user.isAdmin() ? "/borrow/all-records" : "/borrow/my-records"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }

    /**
     * 师生查询本人借用记录
     */
    @GetMapping("/my-records")
    public String myRecords(@RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                            @RequestParam(value = "pageSize", defaultValue = "8") int pageSize,
                            Model model) {
        SysUser user = UserContext.getUser();
        IPage<EquipmentBorrowRecord> pageData = borrowRecordService.queryUserRecordsPage(user.getUserId(), pageNum, pageSize);
        model.addAttribute("page", pageData);
        return "borrow/my-records";
    }

    /**
     * 管理员查询全校所有借用记录
     */
    @RequireRole("ADMIN")
    @GetMapping("/all-records")
    public String allRecords(@RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                             @RequestParam(value = "pageSize", defaultValue = "8") int pageSize,
                             @RequestParam(value = "keyword", required = false) String keyword,
                             @RequestParam(value = "status", required = false) String status,
                             Model model) {
        IPage<EquipmentBorrowRecord> pageData = borrowRecordService.queryAllRecordsPage(pageNum, pageSize, keyword, status);
        model.addAttribute("page", pageData);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "borrow/all-records";
    }
}
