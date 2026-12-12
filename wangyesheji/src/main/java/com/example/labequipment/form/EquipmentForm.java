package com.example.labequipment.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 设备资产录入/编辑表单
 */
public class EquipmentForm implements Serializable {

    private Long eqId;

    @NotBlank(message = "资产编号不能为空")
    private String assetCode;

    @NotBlank(message = "设备名称不能为空")
    private String eqName;

    @NotNull(message = "请选择所属实验室")
    private Long labId;

    @NotBlank(message = "请选择或填写设备类别")
    private String category;

    private String modelSpec;

    @NotNull(message = "请选择初始设备状态")
    private Integer status; // 0:空闲, 1:借出, 2:维修中

    private String keeper;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate buyDate;

    private String description;

    public EquipmentForm() {
    }

    public Long getEqId() {
        return eqId;
    }

    public void setEqId(Long eqId) {
        this.eqId = eqId;
    }

    public String getAssetCode() {
        return assetCode;
    }

    public void setAssetCode(String assetCode) {
        this.assetCode = assetCode;
    }

    public String getEqName() {
        return eqName;
    }

    public void setEqName(String eqName) {
        this.eqName = eqName;
    }

    public Long getLabId() {
        return labId;
    }

    public void setLabId(Long labId) {
        this.labId = labId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getModelSpec() {
        return modelSpec;
    }

    public void setModelSpec(String modelSpec) {
        this.modelSpec = modelSpec;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getKeeper() {
        return keeper;
    }

    public void setKeeper(String keeper) {
        this.keeper = keeper;
    }

    public LocalDate getBuyDate() {
        return buyDate;
    }

    public void setBuyDate(LocalDate buyDate) {
        this.buyDate = buyDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
