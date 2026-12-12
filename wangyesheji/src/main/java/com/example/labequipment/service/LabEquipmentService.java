package com.example.labequipment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labequipment.dto.EquipmentQueryDTO;
import com.example.labequipment.entity.LabEquipment;
import com.example.labequipment.form.EquipmentForm;

import java.util.List;

public interface LabEquipmentService extends IService<LabEquipment> {

    /**
     * 多条件组合查询设备列表 (分页支持: 模糊搜索、实验室、状态、类别、资产编号)
     */
    IPage<LabEquipment> queryEquipmentPage(EquipmentQueryDTO queryDTO);

    /**
     * 查询单台设备详情 (包含所属实验室名称和房间号)
     */
    LabEquipment getDetailById(Long eqId);

    /**
     * 新增设备资产
     */
    void saveEquipment(EquipmentForm form);

    /**
     * 编辑设备资产
     */
    void updateEquipment(EquipmentForm form);

    /**
     * 逻辑删除/归档设备
     */
    void archiveEquipment(Long eqId);

    /**
     * 变更设备状态 (如设置为维修中/恢复空闲)
     */
    void setEquipmentStatus(Long eqId, Integer newStatus);

    /**
     * 获取数据库中已有的所有设备类别清单 (用于筛选下拉框)
     */
    List<String> listCategories();
}
