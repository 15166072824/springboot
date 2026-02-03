package dangod.springboot.module.sports.dto;

import java.util.Date;

public class PhysicalTestDTO {
    private Long id;
    private Long studentId;
    private String studentNo;
    private String studentName;
    private String className;
    private Date testDate;
    private String semester;
    private Double height;
    private Double weight;
    private Double bmi;
    private Integer vitalCapacity;
    private Double run50m;
    private Double sitAndReach;
    private Double standingLongJump;
    private String run800m;
    private String run1000m;
    private Integer sitUps;
    private Integer pullUps;
    private Double totalScore;
    private String grade;
    private Boolean isPassed;
    private Boolean isWeak;
    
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
    
    public String getStudentNo() {
        return studentNo;
    }
    
    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getClassName() {
        return className;
    }
    
    public void setClassName(String className) {
        this.className = className;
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
    
    public Boolean getIsWeak() {
        return isWeak;
    }
    
    public void setIsWeak(Boolean isWeak) {
        this.isWeak = isWeak;
    }
}
