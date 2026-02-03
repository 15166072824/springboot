package dangod.springboot.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "t_fitness_test")
public class FitnessTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @Column(name = "test_year", nullable = false, length = 10)
    private String testYear;
    
    @Column(name = "test_date")
    private LocalDate testDate;
    
    @Column(name = "height", precision = 5, scale = 1)
    private BigDecimal height;
    
    @Column(name = "weight", precision = 5, scale = 1)
    private BigDecimal weight;
    
    @Column(name = "vital_capacity")
    private Integer vitalCapacity;
    
    @Column(name = "fifty_meter", precision = 4, scale = 1)
    private BigDecimal fiftyMeter;
    
    @Column(name = "sit_and_reach", precision = 4, scale = 1)
    private BigDecimal sitAndReach;
    
    @Column(name = "one_thousand_meter", precision = 5, scale = 1)
    private BigDecimal oneThousandMeter;
    
    @Column(name = "eight_hundred_meter", precision = 5, scale = 1)
    private BigDecimal eightHundredMeter;
    
    @Column(name = "pull_up")
    private Integer pullUp;
    
    @Column(name = "sit_ups")
    private Integer sitUps;
    
    @Column(name = "long_jump", precision = 4, scale = 1)
    private BigDecimal longJump;
    
    @Column(name = "total_score", precision = 5, scale = 1)
    private BigDecimal totalScore;
    
    @Column(name = "grade", length = 2)
    private String grade;
    
    @Column(name = "is_pass")
    private Boolean isPass;
}
