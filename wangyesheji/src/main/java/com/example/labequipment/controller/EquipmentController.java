package com.example.labequipment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.labequipment.dto.EquipmentQueryDTO;
import com.example.labequipment.dto.OperationFeedbackDTO;
import com.example.labequipment.entity.LabEquipment;
import com.example.labequipment.entity.LabRoom;
import com.example.labequipment.form.EquipmentForm;
import com.example.labequipment.security.RequireRole;
import com.example.labequipment.service.LabEquipmentService;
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
@RequestMapping("/equipment")
public class EquipmentController {

    @Autowired
    private LabEquipmentService equipmentService;

    @Autowired
    private LabRoomService roomService;

    /**
     * 设备列表与多条件组合查询页面
     */
    @GetMapping("/list")
    public String list(@ModelAttribute("queryDTO") EquipmentQueryDTO queryDTO, Model model) {
        IPage<LabEquipment> pageData = equipmentService.queryEquipmentPage(queryDTO);
        List<LabRoom> enabledRooms = roomService.listEnabledRooms();
        List<String> categories = equipmentService.listCategories();

        model.addAttribute("page", pageData);
        model.addAttribute("labs", enabledRooms);
        model.addAttribute("categories", categories);
        return "equipment/list";
    }

    /**
     * 设备资产详情卡片
     */
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        LabEquipment equipment = equipmentService.getDetailById(id);
        if (equipment == null) {
            return "error/404";
        }
        model.addAttribute("equipment", equipment);
        return "equipment/detail";
    }

    /**
     * 进入新增设备页面 (仅管理员)
     */
    @RequireRole("ADMIN")
    @GetMapping("/add")
    public String addForm(Model model) {
        if (!model.containsAttribute("form")) {
            EquipmentForm form = new EquipmentForm();
            form.setStatus(0); // 默认为空闲
            model.addAttribute("form", form);
        }
        model.addAttribute("labs", roomService.listEnabledRooms());
        return "equipment/add";
    }

    /**
     * 处理新增设备提交 (仅管理员)
     */
    @RequireRole("ADMIN")
    @PostMapping("/add")
    public String doAdd(@Valid @ModelAttribute("form") EquipmentForm form,
                        BindingResult bindingResult,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("labs", roomService.listEnabledRooms());
            return "equipment/add";
        }

        equipmentService.saveEquipment(form);

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "设备资产录入成功",
                "设备【" + form.getEqName() + "】已成功加入资产台账，分配至指定实验室。",
                form.getEqName(),
                "/equipment/list"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }

    /**
     * 进入编辑设备页面 (仅管理员)
     */
    @RequireRole("ADMIN")
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        LabEquipment equipment = equipmentService.getDetailById(id);
        if (equipment == null) {
            return "error/404";
        }

        if (!model.containsAttribute("form")) {
            EquipmentForm form = new EquipmentForm();
            form.setEqId(equipment.getEqId());
            form.setAssetCode(equipment.getAssetCode());
            form.setEqName(equipment.getEqName());
            form.setLabId(equipment.getLabId());
            form.setCategory(equipment.getCategory());
            form.setModelSpec(equipment.getModelSpec());
            form.setStatus(equipment.getStatus());
            form.setKeeper(equipment.getKeeper());
            form.setBuyDate(equipment.getBuyDate());
            form.setDescription(equipment.getDescription());
            model.addAttribute("form", form);
        }

        model.addAttribute("equipment", equipment);
        model.addAttribute("labs", roomService.listEnabledRooms());
        return "equipment/edit";
    }

    /**
     * 处理修改设备提交 (仅管理员)
     */
    @RequireRole("ADMIN")
    @PostMapping("/edit")
    public String doEdit(@Valid @ModelAttribute("form") EquipmentForm form,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("labs", roomService.listEnabledRooms());
            return "equipment/edit";
        }

        equipmentService.updateEquipment(form);

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "设备信息修改成功",
                "设备【" + form.getEqName() + "】的资产信息与参数已成功同步更新。",
                form.getEqName(),
                "/equipment/list"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }

    /**
     * 归档/逻辑删除设备 (仅管理员)
     */
    @RequireRole("ADMIN")
    @PostMapping("/archive/{id}")
    public String archive(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        LabEquipment eq = equipmentService.getById(id);
        String name = eq != null ? eq.getEqName() : "设备#" + id;

        equipmentService.archiveEquipment(id);

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "设备资产归档成功",
                "设备【" + name + "】已从在库台账中移出并完成逻辑归档，历史借用凭证已完整保留。",
                name,
                "/equipment/list"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }

    /**
     * 设置设备状态 (例如维修中/空闲切换) (仅管理员)
     */
    @RequireRole("ADMIN")
    @PostMapping("/status/{id}")
    public String changeStatus(@PathVariable("id") Long id,
                               @RequestParam("status") Integer status,
                               RedirectAttributes redirectAttributes) {
        equipmentService.setEquipmentStatus(id, status);
        LabEquipment eq = equipmentService.getById(id);
        String name = eq != null ? eq.getEqName() : "设备#" + id;
        String statusName = (status == 2) ? "维修中" : "空闲";

        OperationFeedbackDTO feedback = OperationFeedbackDTO.success(
                "设备状态更新成功",
                "设备【" + name + "】运行状态已调整为【" + statusName + "】。",
                name,
                "/equipment/list"
        );
        redirectAttributes.addFlashAttribute("feedback", feedback);
        return "redirect:/transition/feedback";
    }
}
