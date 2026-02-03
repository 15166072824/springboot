package dangod.springboot.module.sports.dto;

import java.util.ArrayList;
import java.util.List;

public class ImportResultDTO {
    private boolean success;
    private int totalCount;
    private int successCount;
    private int failCount;
    private List<String> errorMessages;
    
    public ImportResultDTO() {
        this.errorMessages = new ArrayList<>();
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public int getTotalCount() {
        return totalCount;
    }
    
    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }
    
    public int getSuccessCount() {
        return successCount;
    }
    
    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }
    
    public int getFailCount() {
        return failCount;
    }
    
    public void setFailCount(int failCount) {
        this.failCount = failCount;
    }
    
    public List<String> getErrorMessages() {
        return errorMessages;
    }
    
    public void setErrorMessages(List<String> errorMessages) {
        this.errorMessages = errorMessages;
    }
    
    public void addErrorMessage(String message) {
        this.errorMessages.add(message);
    }
}
