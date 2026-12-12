package com.example.labequipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labequipment.config.BusinessException;
import com.example.labequipment.dto.EquipmentQueryDTO;
import com.example.labequipment.entity.LabEquipment;
import com.example.labequipment.entity.LabRoom;
import com.example.labequipment.form.EquipmentForm;
import com.example.labequipment.mapper.LabEquipmentMapper;
import com.example.labequipment.mapper.LabRoomMapper;
import com.example.labequipment.service.LabEquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LabEquipmentServiceImpl extends ServiceImpl<LabEquipmentMapper, LabEquipment> implements LabEquipmentService {

    @Autowired
    private LabRoomMapper roomMapper;

    @Override
    public IPage<LabEquipment> queryEquipmentPage(EquipmentQueryDTO queryDTO) {
        Page<LabEquipment> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        QueryWrapper<LabEquipment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("e.is_deleted", 0);

        if (queryDTO.getKeyword() != null) {
            queryWrapper.like("e.eq_name", queryDTO.getKeyword());
        }
        if (queryDTO.getLabId() != null) {
            queryWrapper.eq("e.lab_id", queryDTO.getLabId());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq("e.status", queryDTO.getStatus());
        }
        if (queryDTO.getCategory() != null) {
            queryWrapper.eq("e.category", queryDTO.getCategory());
        }
        if (queryDTO.getAssetCode() != null) {
            queryWrapper.eq("e.asset_code", queryDTO.getAssetCode());
        }

        queryWrapper.orderByDesc("e.created_at");

        return baseMapper.selectEquipmentPage(page, queryWrapper);
    }

    @Override
    public LabEquipment getDetailById(Long eqId) {
        if (eqId == null) {
            return null;
        }
        return baseMapper.selectEquipmentDetailById(eqId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEquipment(EquipmentForm form) {
        // 1. 资产编号唯一性校验
        LambdaQueryWrapper<LabEquipment> codeCheck = new LambdaQueryWrapper<>();
        codeCheck.eq(LabEquipment::getAssetCode, form.getAssetCode().trim());
        if (count(codeCheck) > 0) {
            throw new BusinessException("资产编号【" + form.getAssetCode() + "】已存在，请核对后更换资产编号！", "/equipment/add");
        }

        // 2. 所属实验室必须真实存在且已启用
        LabRoom room = roomMapper.selectById(form.getLabId());
        if (room == null || room.getEnabled() == 0) {
            throw new BusinessException("所选实验室不存在或已被停用，无法录入设备！", "/equipment/add");
        }

        LabEquipment eq = new LabEquipment();
        eq.setAssetCode(form.getAssetCode().trim());
        eq.setEqName(form.getEqName().trim());
        eq.setLabId(form.getLabId());
        eq.setCategory(form.getCategory().trim());
        eq.setModelSpec(form.getModelSpec() != null ? form.getModelSpec().trim() : null);
        eq.setStatus(form.getStatus() != null ? form.getStatus() : 0);
        eq.setKeeper(form.getKeeper() != null && !form.getKeeper().trim().isEmpty() ? form.getKeeper().trim() : null);
        eq.setBuyDate(form.getBuyDate());
        eq.setDescription(form.getDescription());
        eq.setIsDemo(1); // 用户新增数据均归为演示资产
        eq.setIsDeleted(0);

        save(eq);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEquipment(EquipmentForm form) {
        if (form.getEqId() == null) {
            throw new BusinessException("设备ID不能为空");
        }
        LabEquipment existing = getById(form.getEqId());
        if (existing == null) {
            throw new BusinessException("待修改的设备记录不存在！", "/equipment/list");
        }

        // 1. 资产编号防重
        LambdaQueryWrapper<LabEquipment> codeCheck = new LambdaQueryWrapper<>();
        codeCheck.eq(LabEquipment::getAssetCode, form.getAssetCode().trim())
                 .ne(LabEquipment::getEqId, form.getEqId());
        if (count(codeCheck) > 0) {
            throw new BusinessException("资产编号【" + form.getAssetCode() + "】已被其他设备占用，请修改！", "/equipment/edit/" + form.getEqId());
        }

        // 2. 状态变更校验
        if (existing.getStatus() == 1 && form.getStatus() != null && form.getStatus() != 1) {
            throw new BusinessException("该设备当前处于【借出】状态，不能直接强行变更为空闲或维修！必须由借用人正常归还。", "/equipment/edit/" + form.getEqId());
        }

        // 3. 实验室有效性校验
        LabRoom room = roomMapper.selectById(form.getLabId());
        if (room == null || room.getEnabled() == 0) {
            throw new BusinessException("所选所属实验室无效或已停用！", "/equipment/edit/" + form.getEqId());
        }

        existing.setAssetCode(form.getAssetCode().trim());
        existing.setEqName(form.getEqName().trim());
        existing.setLabId(form.getLabId());
        existing.setCategory(form.getCategory().trim());
        existing.setModelSpec(form.getModelSpec() != null ? form.getModelSpec().trim() : null);
        existing.setStatus(form.getStatus());
        existing.setKeeper(form.getKeeper() != null && !form.getKeeper().trim().isEmpty() ? form.getKeeper().trim() : null);
        existing.setBuyDate(form.getBuyDate());
        existing.setDescription(form.getDescription());

        updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveEquipment(Long eqId) {
        LabEquipment eq = getById(eqId);
        if (eq == null) {
            throw new BusinessException("设备不存在或已被归档", "/equipment/list");
        }
        if (eq.getStatus() == 1) {
            throw new BusinessException("该设备当前处于【借出】状态，严禁归档！请待设备按规定归还后再执行归档操作。", "/equipment/list");
        }
        // 执行逻辑删除
        removeById(eqId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setEquipmentStatus(Long eqId, Integer newStatus) {
        LabEquipment eq = getById(eqId);
        if (eq == null) {
            throw new BusinessException("设备不存在", "/equipment/list");
        }
        if (eq.getStatus() == 1) {
            throw new BusinessException("借出中的设备不能直接切换状态，必须先归还！", "/equipment/list");
        }
        eq.setStatus(newStatus);
        updateById(eq);
    }

    @Override
    public List<String> listCategories() {
        QueryWrapper<LabEquipment> wrapper = new QueryWrapper<>();
        wrapper.select("DISTINCT category").eq("is_deleted", 0).isNotNull("category");
        return list(wrapper).stream()
                .map(LabEquipment::getCategory)
                .filter(c -> c != null && !c.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }
}
