package dangod.springboot.module.sports.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "sports_physical_test")
public class PhysicalTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    
    @Column(name = "test_date")
    private Date testDate;
    
    @Column(name = "semester")
    private String semester;
    
    @Column(name = "height")
    private Double height;
    
    @Column(name = "weight")
    private Double weight;
    
    @Column(name = "bmi")
    private Double bmi;
    
    @Column(name = "vital_capacity")
    private Integer vitalCapacity;
    
    @Column(name = "run_50m")
    private Double run50m;
    
    @Column(name = "sit_and_reach")
    private Double sitAndReach;
    
    @Column(name = "standing_long_jump")
    private Double standingLongJump;
    
    @Column(name = "run_800m")
    private String run800m;
    
    @Column(name = "run_1000m")
    private String run1000m;
    
    @Column(name = "sit_ups")
    private Integer sitUps;
    
    @Column(name = "pull_ups")
    private Integer pullUps;
    
    @Column(name = "total_score")
    private Double totalScore;
    
    @Column(name = "grade")
    private String grade;
    
    @Column(name = "is_passed")
    private Boolean isPassed;
    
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
    
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public Date getTestDate() {
        return testDate;
    }
    
    public void setTestDate(Date testDate) {
        this.testDate = testDate;
    }
    
    public String getSemester() {
        return semester;
    }
    
    public void setSemester(String semester) {
        this.semester = semester;
    }
    
    public Double getHeight() {
        return height;
    }
    
    public void setHeight(Double height) {
        this.height = height;
    }
    
    public Double getWeight() {
        return weight;
    }
    
    public void setWeight(Double weight) {
        this.weight = weight;
    }
    
    public Double getBmi() {
        return bmi;
    }
    
    public void setBmi(Double bmi) {
        this.bmi = bmi;
    }
    
    public Integer getVitalCapacity() {
        return vitalCapacity;
    }
    
    public void setVitalCapacity(Integer vitalCapacity) {
        this.vitalCapacity = vitalCapacity;
    }
    
    public Double getRun50m() {
        return run50m;
    }
    
    public void setRun50m(Double run50m) {
        this.run50m = run50m;
    }
    
    public Double getSitAndReach() {
        return sitAndReach;
    }
    
    public void setSitAndReach(Double sitAndReach) {
        this.sitAndReach = sitAndReach;
    }
    
    public Double getStandingLongJump() {
        return standingLongJump;
    }
    
    public void setStandingLongJump(Double standingLongJump) {
        this.standingLongJump = standingLongJump;
    }
    
    public String getRun800m() {
        return run800m;
    }
    
    public void setRun800m(String run800m) {
        this.run800m = run800m;
    }
    
    public String getRun1000m() {
        return run1000m;
    }
    
    public void setRun1000m(String run1000m) {
        this.run1000m = run1000m;
    }
    
    public Integer getSitUps() {
        return sitUps;
    }
    
    public void setSitUps(Integer sitUps) {
        this.sitUps = sitUps;
    }
    
    public Integer getPullUps() {
        return pullUps;
    }
    
    public void setPullUps(Integer pullUps) {
        this.pullUps = pullUps;
    }
    
    public Double getTotalScore() {
        return totalScore;
    }
    
    public void setTotalScore(Double totalScore) {
        this.totalScore = totalScore;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
    }
    
    public Boolean getIsPassed() {
        return isPassed;
    }
    
    public void setIsPassed(Boolean isPassed) {
        this.isPassed = isPassed;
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
