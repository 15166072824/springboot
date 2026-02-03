package dangod.springboot.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "t_equipment")
public class Equipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "equipment_no", unique = true, nullable = false, length = 30)
    private String equipmentNo;
    
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    
    @Column(name = "category", length = 30)
    private String category;
    
    @Column(name = "brand", length = 50)
    private String brand;
    
    @Column(name = "model", length = 50)
    private String model;
    
    @Column(name = "total_quantity")
    private Integer totalQuantity;
    
    @Column(name = "available_quantity")
    private Integer availableQuantity;
    
    @Column(name = "min_stock")
    private Integer minStock;
    
    @Column(name = "unit", length = 20)
    private String unit;
    
    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(name = "purchase_date")
    private LocalDate purchaseDate;
    
    @Column(name = "location", length = 100)
    private String location;
    
    @Column(name = "status", length = 20)
    private String status;
    
    @Column(name = "remark", length = 200)
    private String remark;
}
