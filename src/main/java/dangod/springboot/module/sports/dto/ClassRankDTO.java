package dangod.springboot.module.sports.dto;

public class ClassRankDTO {
    private Long studentId;
    private String studentNo;
    private String studentName;
    private int rank;
    private Double totalDistance;
    private Integer totalDuration;
    private Integer exerciseDays;
    private Double averageDistance;
    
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
    
    public Integer getExerciseDays() {
        return exerciseDays;
    }
    
    public void setExerciseDays(Integer exerciseDays) {
        this.exerciseDays = exerciseDays;
    }
    
    public Double getAverageDistance() {
        return averageDistance;
    }
    
    public void setAverageDistance(Double averageDistance) {
        this.averageDistance = averageDistance;
    }
}
