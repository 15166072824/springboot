package dangod.springboot.module.sports.enums;

public enum RepairStatus {
    PENDING("待处理"),
    PROCESSING("处理中"),
    COMPLETED("已完成"),
    CANCELLED("已取消");
    
    private final String label;
    
    RepairStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}
