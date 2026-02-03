package dangod.springboot.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "t_student")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "student_no", unique = true, nullable = false, length = 20)
    private String studentNo;
    
    @Column(name = "name", nullable = false, length = 20)
    private String name;
    
    @Column(name = "gender", length = 10)
    private String gender;
    
    @Column(name = "birthday")
    private LocalDate birthday;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    private Clazz clazz;
    
    @Column(name = "is_weak")
    private Boolean isWeak = false;
    
    @Column(name = "weak_reason", length = 200)
    private String weakReason;
    
    @Column(name = "phone", length = 20)
    private String phone;
    
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;
}
