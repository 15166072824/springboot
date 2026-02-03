package dangod.springboot.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "t_equipment_repair")
public class EquipmentRepair {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;
    
    @Column(name = "report_date")
    private LocalDate reportDate;
    
    @Column(name = "reporter", length = 50)
    private String reporter;
    
    @Column(name = "problem_description", length = 500)
    private String problemDescription;
    
    @Column(name = "repair_cost", precision = 10, scale = 2)
    private java.math.BigDecimal repairCost;
    
    @Column(name = "repair_date")
    private LocalDate repairDate;
    
    @Column(name = "repair_result", length = 500)
    private String repairResult;
    
    @Column(name = "status", length = 20)
    private String status;
    
    @Column(name = "remark", length = 200)
    private String remark;
}
