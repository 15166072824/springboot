package dangod.springboot.module.sports.service;

import dangod.springboot.module.sports.dto.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;

public interface EquipmentService {
    
    EquipmentDTO addEquipment(EquipmentDTO dto);
    
    EquipmentDTO updateEquipment(Long id, EquipmentDTO dto);
    
    EquipmentDTO getEquipmentById(Long id);
    
    List<EquipmentDTO> getAllEquipment();
    
    List<EquipmentDTO> getEquipmentByCategory(String category);
    
    List<EquipmentDTO> getLowStockEquipment();
    
    void deleteEquipment(Long id);
    
    EquipmentBorrowDTO borrowEquipment(EquipmentBorrowDTO dto);
    
    EquipmentBorrowDTO returnEquipment(Long borrowId);
    
    List<EquipmentBorrowDTO> getBorrowRecords(Long equipmentId);
    
    List<EquipmentBorrowDTO> getStudentBorrowRecords(Long studentId);
    
    List<EquipmentBorrowDTO> getOverdueBorrows();
    
    void checkOverdueBorrows();
    
    void sendOverdueReminder();
    
    EquipmentRepairDTO reportRepair(EquipmentRepairDTO dto);
    
    EquipmentRepairDTO handleRepair(Long repairId, String handler, String result, Double cost);
    
    List<EquipmentRepairDTO> getRepairRecords(Long equipmentId);
    
    List<EquipmentRepairDTO> getPendingRepairs();
    
    void exportAnnualReport(int year, HttpServletResponse response) throws IOException;
    
    EquipmentStatisticsDTO getEquipmentStatistics();
}
