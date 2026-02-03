package dangod.springboot.module.sports.enums;

public enum BorrowStatus {
    BORROWED("借出中"),
    RETURNED("已归还"),
    OVERDUE("已逾期"),
    DAMAGED("损坏待处理");
    
    private final String label;
    
    BorrowStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}
