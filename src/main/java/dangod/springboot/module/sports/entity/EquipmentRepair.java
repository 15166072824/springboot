package dangod.springboot.module.sports.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "sports_equipment_repair")
public class EquipmentRepair {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "equipment_id", nullable = false)
    private Long equipmentId;
    
    @Column(name = "reporter_id")
    private Long reporterId;
    
    @Column(name = "reporter_type")
    private String reporterType;
    
    @Column(name = "damage_description", nullable = false)
    private String damageDescription;
    
    @Column(name = "damage_date")
    private Date damageDate;
    
    @Column(name = "damage_location")
    private String damageLocation;
    
    @Column(name = "damage_cause")
    private String damageCause;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;
    
    @Column(name = "status")
    private String status;
    
    @Column(name = "repair_cost")
    private Double repairCost;
    
    @Column(name = "repair_date")
    private Date repairDate;
    
    @Column(name = "repair_result")
    private String repairResult;
    
    @Column(name = "handler")
    private String handler;
    
    @Column(name = "remark")
    private String remark;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = new Date();
        updateTime = new Date();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = new Date();
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getEquipmentId() {
        return equipmentId;
    }
    
    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }
    
    public Long getReporterId() {
        return reporterId;
    }
    
    public void setReporterId(Long reporterId) {
        this.reporterId = reporterId;
    }
    
    public String getReporterType() {
        return reporterType;
    }
    
    public void setReporterType(String reporterType) {
        this.reporterType = reporterType;
    }
    
    public String getDamageDescription() {
        return damageDescription;
    }
    
    public void setDamageDescription(String damageDescription) {
        this.damageDescription = damageDescription;
    }
    
    public Date getDamageDate() {
        return damageDate;
    }
    
    public void setDamageDate(Date damageDate) {
        this.damageDate = damageDate;
    }
    
    public String getDamageLocation() {
        return damageLocation;
    }
    
    public void setDamageLocation(String damageLocation) {
        this.damageLocation = damageLocation;
    }
    
    public String getDamageCause() {
        return damageCause;
    }
    
    public void setDamageCause(String damageCause) {
        this.damageCause = damageCause;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Double getRepairCost() {
        return repairCost;
    }
    
    public void setRepairCost(Double repairCost) {
        this.repairCost = repairCost;
    }
    
    public Date getRepairDate() {
        return repairDate;
    }
    
    public void setRepairDate(Date repairDate) {
        this.repairDate = repairDate;
    }
    
    public String getRepairResult() {
        return repairResult;
    }
    
    public void setRepairResult(String repairResult) {
        this.repairResult = repairResult;
    }
    
    public String getHandler() {
        return handler;
    }
    
    public void setHandler(String handler) {
        this.handler = handler;
    }
    
    public String getRemark() {
        return remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    public Date getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
