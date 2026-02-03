package dangod.springboot.module.sports.dto;

import java.util.Date;

public class DailyStatisticsDTO {
    private Date date;
    private int totalStudents;
    private int activeStudents;
    private int inactiveStudents;
    private double participationRate;
    private Double totalDistance;
    private Integer totalDuration;
    private Double averageDistance;
    private Double maxDistance;
    private String topStudentName;
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    public int getTotalStudents() {
        return totalStudents;
    }
    
    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }
    
    public int getActiveStudents() {
        return activeStudents;
    }
    
    public void setActiveStudents(int activeStudents) {
        this.activeStudents = activeStudents;
    }
    
    public int getInactiveStudents() {
        return inactiveStudents;
    }
    
    public void setInactiveStudents(int inactiveStudents) {
        this.inactiveStudents = inactiveStudents;
    }
    
    public double getParticipationRate() {
        return participationRate;
    }
    
    public void setParticipationRate(double participationRate) {
        this.participationRate = participationRate;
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
    
    public Double getAverageDistance() {
        return averageDistance;
    }
    
    public void setAverageDistance(Double averageDistance) {
        this.averageDistance = averageDistance;
    }
    
    public Double getMaxDistance() {
        return maxDistance;
    }
    
    public void setMaxDistance(Double maxDistance) {
        this.maxDistance = maxDistance;
    }
    
    public String getTopStudentName() {
        return topStudentName;
    }
    
    public void setTopStudentName(String topStudentName) {
        this.topStudentName = topStudentName;
    }
    
    public void calculateParticipationRate() {
        if (totalStudents > 0) {
            this.participationRate = (double) activeStudents / totalStudents * 100;
        }
    }
}
