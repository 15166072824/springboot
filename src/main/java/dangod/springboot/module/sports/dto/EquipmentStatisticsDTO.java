package dangod.springboot.module.sports.dto;

import java.util.Map;

public class EquipmentStatisticsDTO {
    private Long totalEquipment;
    private Long totalQuantity;
    private Long borrowedQuantity;
    private Long damagedQuantity;
    private Long maintenanceQuantity;
    private Long availableQuantity;
    private Integer lowStockCount;
    private Long overdueBorrowCount;
    private Long pendingRepairCount;
    private Map<String, Long> categoryDistribution;
    private Map<String, Long> statusDistribution;

    public Long getTotalEquipment() {
        return totalEquipment;
    }

    public void setTotalEquipment(Long totalEquipment) {
        this.totalEquipment = totalEquipment;
    }

    public Long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Long getBorrowedQuantity() {
        return borrowedQuantity;
    }

    public void setBorrowedQuantity(Long borrowedQuantity) {
        this.borrowedQuantity = borrowedQuantity;
    }

    public Long getDamagedQuantity() {
        return damagedQuantity;
    }

    public void setDamagedQuantity(Long damagedQuantity) {
        this.damagedQuantity = damagedQuantity;
    }

    public Long getMaintenanceQuantity() {
        return maintenanceQuantity;
    }

    public void setMaintenanceQuantity(Long maintenanceQuantity) {
        this.maintenanceQuantity = maintenanceQuantity;
    }

    public Long getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Long availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(Integer lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public Long getOverdueBorrowCount() {
        return overdueBorrowCount;
    }

    public void setOverdueBorrowCount(Long overdueBorrowCount) {
        this.overdueBorrowCount = overdueBorrowCount;
    }

    public Long getPendingRepairCount() {
        return pendingRepairCount;
    }

    public void setPendingRepairCount(Long pendingRepairCount) {
        this.pendingRepairCount = pendingRepairCount;
    }

    public Map<String, Long> getCategoryDistribution() {
        return categoryDistribution;
    }

    public void setCategoryDistribution(Map<String, Long> categoryDistribution) {
        this.categoryDistribution = categoryDistribution;
    }

    public Map<String, Long> getStatusDistribution() {
        return statusDistribution;
    }

    public void setStatusDistribution(Map<String, Long> statusDistribution) {
        this.statusDistribution = statusDistribution;
    }
}
