package dangod.springboot.module.sports.dto;

public class DailyRankDTO {
    private Long studentId;
    private String studentNo;
    private String studentName;
    private String className;
    private int rank;
    private Double totalDistance;
    private Integer totalDuration;
    private Integer exerciseCount;
    private Double averagePace;
    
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
    
    public int getRank() {
        return rank;
    }
    
    public void setRank(int rank) {
        this.rank = rank;
    }
    
    public Double getTotalDistance() {
        return totalDistance;
    }
    
    public void setTotalDistance(Double totalDistance) {
        this.totalDistance = totalDistance;
    }
    
    public Integer getTotalDuration() {
        return totalDuration;
    }
    
    public void setTotalDuration(Integer totalDuration) {
        this.totalDuration = totalDuration;
    }
    
    public Integer getExerciseCount() {
        return exerciseCount;
    }
    
    public void setExerciseCount(Integer exerciseCount) {
        this.exerciseCount = exerciseCount;
    }
    
    public Double getAveragePace() {
        return averagePace;
    }
    
    public void setAveragePace(Double averagePace) {
        this.averagePace = averagePace;
    }
}
