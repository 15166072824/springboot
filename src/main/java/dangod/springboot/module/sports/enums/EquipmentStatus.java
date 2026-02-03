package dangod.springboot.module.sports.enums;

public enum EquipmentStatus {
    NORMAL("正常"),
    BORROWED("借出中"),
    DAMAGED("损坏"),
    MAINTENANCE("维修中"),
    SCRAPPED("报废");
    
    private final String label;
    
    EquipmentStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}
