package dangod.springboot.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "t_equipment_borrow")
public class EquipmentBorrow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;
    
    @Column(name = "borrower_type", length = 20)
    private String borrowerType;
    
    @Column(name = "borrower_id")
    private Integer borrowerId;
    
    @Column(name = "borrower_name", length = 50)
    private String borrowerName;
    
    @Column(name = "quantity")
    private Integer quantity;
    
    @Column(name = "borrow_date")
    private LocalDate borrowDate;
    
    @Column(name = "expected_return_date")
    private LocalDate expectedReturnDate;
    
    @Column(name = "actual_return_date")
    private LocalDate actualReturnDate;
    
    @Column(name = "purpose", length = 200)
    private String purpose;
    
    @Column(name = "status", length = 20)
    private String status;
    
    @Column(name = "is_overdue")
    private Boolean isOverdue = false;
    
    @Column(name = "remark", length = 200)
    private String remark;
}
