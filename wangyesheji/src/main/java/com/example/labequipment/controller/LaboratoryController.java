package com.example.labequipment.controller;

import com.example.labequipment.dto.OperationFeedbackDTO;
import com.example.labequipment.entity.LabRoom;
import com.example.labequipment.form.LabRoomForm;
import com.example.labequipment.security.RequireRole;
import com.example.labequipment.service.LabRoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/laboratory")
public class LaboratoryController {

    @Autowired
    private LabRoomService roomService;

    /**
     * 实验室名录与管理列表
     */
    @GetMapping("/list")
    public String list(Model model) {
        List<LabRoom> rooms = roomService.listAllRooms();
        model.addAttribute("labs", rooms);
        return "laboratory/list";
    }

    /**
     * 新增实验室页面 (仅管理员)
     */
    @RequireRole("ADMIN")
    @GetMapping("/add")
    public String addForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new LabRoomForm());
        }
        return "laboratory/add";
    }

    /**
     * 处理新增实验室 (仅管理员)
     */
    @RequireRole("ADMIN")
    @PostMapping("/add")
    public String doAdd(@Valid @ModelAttribute("form") LabRoomForm form,
                        BindingResult bindingResult,
                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "laboratory/add";
        }

        roomService.saveRoom(form);

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "实验室添加成功",
                "实验室【" + form.getLabName() + "】（" + form.getBuildingName() + " " + form.getRoomNo() + "）已成功录入名录。",
                form.getLabName(),
                "/laboratory/list"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }

    /**
     * 编辑实验室页面 (仅管理员)
     */
    @RequireRole("ADMIN")
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        LabRoom room = roomService.getById(id);
        if (room == null) {
            return "error/404";
        }

        if (!model.containsAttribute("form")) {
            LabRoomForm form = new LabRoomForm();
            form.setLabId(room.getLabId());
            form.setLabName(room.getLabName());
            form.setBuildingName(room.getBuildingName());
            form.setRoomNo(room.getRoomNo());
            form.setDescription(room.getDescription());
            form.setEnabled(room.getEnabled());
            model.addAttribute("form", form);
        }
        model.addAttribute("room", room);
        return "laboratory/edit";
    }

    /**
     * 处理编辑实验室 (仅管理员)
     */
    @RequireRole("ADMIN")
    @PostMapping("/edit")
    public String doEdit(@Valid @ModelAttribute("form") LabRoomForm form,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        if (bindingResult.hasErrors()) {
            LabRoom room = roomService.getById(form.getLabId());
            model.addAttribute("room", room);
            return "laboratory/edit";
        }

        roomService.updateRoom(form);

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "实验室信息修改成功",
                "实验室【" + form.getLabName() + "】的空间信息与参数已成功更新。",
                form.getLabName(),
                "/laboratory/list"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }

    /**
     * 启用/停用实验室状态 (仅管理员)
     */
    @RequireRole("ADMIN")
    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        LabRoom room = roomService.getById(id);
        String name = room != null ? room.getLabName() : "实验室#" + id;

        roomService.toggleStatus(id);

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "实验室状态切换成功",
                "实验室【" + name + "】的启用/停用状态已完成更新。",
                name,
                "/laboratory/list"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }
}
