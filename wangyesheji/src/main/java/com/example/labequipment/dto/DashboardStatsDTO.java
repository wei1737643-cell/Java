package com.example.labequipment.dto;

import com.example.labequipment.entity.EquipmentBorrowRecord;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 工作台综合统计数据 DTO
 */
public class DashboardStatsDTO implements Serializable {

    private long totalEquipment;
    private long availableEquipment;
    private long borrowedEquipment;
    private long repairingEquipment;
    private long totalLabs;
    private long myBorrowingCount;
    private long myTotalBorrowCount;

    private List<EquipmentBorrowRecord> recentBorrows = new ArrayList<>();
    private List<LabStatItem> labStats = new ArrayList<>();

    public DashboardStatsDTO() {
    }

    public long getTotalEquipment() {
        return totalEquipment;
    }

    public void setTotalEquipment(long totalEquipment) {
        this.totalEquipment = totalEquipment;
    }

    public long getAvailableEquipment() {
        return availableEquipment;
    }

    public void setAvailableEquipment(long availableEquipment) {
        this.availableEquipment = availableEquipment;
    }

    public long getBorrowedEquipment() {
        return borrowedEquipment;
    }

    public void setBorrowedEquipment(long borrowedEquipment) {
        this.borrowedEquipment = borrowedEquipment;
    }

    public long getRepairingEquipment() {
        return repairingEquipment;
    }

    public void setRepairingEquipment(long repairingEquipment) {
        this.repairingEquipment = repairingEquipment;
    }

    public long getTotalLabs() {
        return totalLabs;
    }

    public void setTotalLabs(long totalLabs) {
        this.totalLabs = totalLabs;
    }

    public long getMyBorrowingCount() {
        return myBorrowingCount;
    }

    public void setMyBorrowingCount(long myBorrowingCount) {
        this.myBorrowingCount = myBorrowingCount;
    }

    public long getMyTotalBorrowCount() {
        return myTotalBorrowCount;
    }

    public void setMyTotalBorrowCount(long myTotalBorrowCount) {
        this.myTotalBorrowCount = myTotalBorrowCount;
    }

    public List<EquipmentBorrowRecord> getRecentBorrows() {
        return recentBorrows;
    }

    public void setRecentBorrows(List<EquipmentBorrowRecord> recentBorrows) {
        this.recentBorrows = recentBorrows;
    }

    public List<LabStatItem> getLabStats() {
        return labStats;
    }

    public void setLabStats(List<LabStatItem> labStats) {
        this.labStats = labStats;
    }

    /**
     * 单个实验室设备分布统计项
     */
    public static class LabStatItem implements Serializable {
        private Long labId;
        private String labName;
        private String fullLocation;
        private long equipmentCount;
        private long availableCount;

        public LabStatItem() {
        }

        public LabStatItem(Long labId, String labName, String fullLocation, long equipmentCount, long availableCount) {
            this.labId = labId;
            this.labName = labName;
            this.fullLocation = fullLocation;
            this.equipmentCount = equipmentCount;
            this.availableCount = availableCount;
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

        public String getFullLocation() {
            return fullLocation;
        }

        public void setFullLocation(String fullLocation) {
            this.fullLocation = fullLocation;
        }

        public long getEquipmentCount() {
            return equipmentCount;
        }

        public void setEquipmentCount(long equipmentCount) {
            this.equipmentCount = equipmentCount;
        }

        public long getAvailableCount() {
            return availableCount;
        }

        public void setAvailableCount(long availableCount) {
            this.availableCount = availableCount;
        }
    }
}
