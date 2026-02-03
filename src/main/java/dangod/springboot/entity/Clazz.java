package dangod.springboot.entity;

import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name = "t_clazz")
public class Clazz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "class_name", nullable = false, length = 50)
    private String className;
    
    @Column(name = "grade", length = 20)
    private String grade;
    
    @Column(name = "head_teacher", length = 20)
    private String headTeacher;
    
    @Column(name = "student_count")
    private Integer studentCount = 0;
    
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;
}
