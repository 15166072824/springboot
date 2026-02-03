package dangod.springboot.module.sports.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "sports_exercise_record")
public class ExerciseRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    
    @Column(name = "exercise_date", nullable = false)
    private Date exerciseDate;
    
    @Column(name = "exercise_type")
    private String exerciseType;
    
    @Column(name = "distance")
    private Double distance;
    
    @Column(name = "duration")
    private Integer duration;
    
    @Column(name = "calories")
    private Integer calories;
    
    @Column(name = "pace")
    private String pace;
    
    @Column(name = "location")
    private String location;
    
    @Column(name = "is_valid", nullable = false)
    private Boolean isValid = true;
    
    @Column(name = "remark")
    private String remark;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = new Date();
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public Date getExerciseDate() {
        return exerciseDate;
    }
    
    public void setExerciseDate(Date exerciseDate) {
        this.exerciseDate = exerciseDate;
    }
    
    public String getExerciseType() {
        return exerciseType;
    }
    
    public void setExerciseType(String exerciseType) {
        this.exerciseType = exerciseType;
    }
    
    public Double getDistance() {
        return distance;
    }
    
    public void setDistance(Double distance) {
        this.distance = distance;
    }
    
    public Integer getDuration() {
        return duration;
    }
    
    public void setDuration(Integer duration) {
        this.duration = duration;
    }
    
    public Integer getCalories() {
        return calories;
    }
    
    public void setCalories(Integer calories) {
        this.calories = calories;
    }
    
    public String getPace() {
        return pace;
    }
    
    public void setPace(String pace) {
        this.pace = pace;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public Boolean getIsValid() {
        return isValid;
    }
    
    public void setIsValid(Boolean isValid) {
        this.isValid = isValid;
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
}
