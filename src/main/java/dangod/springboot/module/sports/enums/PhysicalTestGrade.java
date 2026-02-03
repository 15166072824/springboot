package dangod.springboot.module.sports.enums;

public enum PhysicalTestGrade {
    A("优秀", 90.0),
    B("良好", 80.0),
    C("及格", 60.0),
    D("不及格", 0.0);
    
    private final String label;
    private final double minScore;
    
    PhysicalTestGrade(String label, double minScore) {
        this.label = label;
        this.minScore = minScore;
    }
    
    public String getLabel() {
        return label;
    }
    
    public double getMinScore() {
        return minScore;
    }
    
    public static PhysicalTestGrade fromScore(double score) {
        if (score >= 90.0) {
            return A;
        } else if (score >= 80.0) {
            return B;
        } else if (score >= 60.0) {
            return C;
        } else {
            return D;
        }
    }
}
