package dangod.springboot.module.sports.dto;

import java.util.HashMap;
import java.util.Map;

public class PassRateReportDTO {
    private Long classId;
    private String className;
    private String grade;
    private String semester;
    private int totalStudents;
    private int passedStudents;
    private int failedStudents;
    private double passRate;
    private double averageScore;
    private Map<String, Integer> gradeDistribution;
    
    public PassRateReportDTO() {
        this.gradeDistribution = new HashMap<>();
    }
    
    public Long getClassId() {
        return classId;
    }
    
    public void setClassId(Long classId) {
        this.classId = classId;
    }
    
    public String getClassName() {
        return className;
    }
    
    public void setClassName(String className) {
        this.className = className;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
    }
    
    public String getSemester() {
        return semester;
    }
    
    public void setSemester(String semester) {
        this.semester = semester;
    }
    
    public int getTotalStudents() {
        return totalStudents;
    }
    
    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }
    
    public int getPassedStudents() {
        return passedStudents;
    }
    
    public void setPassedStudents(int passedStudents) {
        this.passedStudents = passedStudents;
    }
    
    public int getFailedStudents() {
        return failedStudents;
    }
    
    public void setFailedStudents(int failedStudents) {
        this.failedStudents = failedStudents;
    }
    
    public double getPassRate() {
        return passRate;
    }
    
    public void setPassRate(double passRate) {
        this.passRate = passRate;
    }
    
    public double getAverageScore() {
        return averageScore;
    }
    
    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }
    
    public Map<String, Integer> getGradeDistribution() {
        return gradeDistribution;
    }
    
    public void setGradeDistribution(Map<String, Integer> gradeDistribution) {
        this.gradeDistribution = gradeDistribution;
    }
    
    public void addGradeCount(String grade, int count) {
        this.gradeDistribution.put(grade, count);
    }
    
    public void calculatePassRate() {
        if (totalStudents > 0) {
            this.passRate = (double) passedStudents / totalStudents * 100;
        }
    }
}
