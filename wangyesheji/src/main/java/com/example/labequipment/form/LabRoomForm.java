package com.example.labequipment.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 实验室新增/编辑表单
 */
public class LabRoomForm implements Serializable {

    private Long labId;

    @NotBlank(message = "实验室名称不能为空")
    private String labName;

    @NotBlank(message = "所属楼栋不能为空")
    private String buildingName;

    @NotBlank(message = "房间号不能为空")
    private String roomNo;

    private String description;

    @NotNull(message = "请选择启用状态")
    private Integer enabled; // 1:启用, 0:停用

    public LabRoomForm() {
        this.enabled = 1;
    }

    public Long getLabId() {
        return labId;
    }

    public void setLabId(Long labId) {
        this.labId = labId;
    }

    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getEnabled() {
        return enabled;
    }

    public void setEnabled(Integer enabled) {
        this.enabled = enabled;
    }
}
