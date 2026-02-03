package dangod.springboot.service;

import dangod.springboot.common.BusinessException;
import dangod.springboot.common.ExcelUtil;
import dangod.springboot.entity.Equipment;
import dangod.springboot.entity.EquipmentBorrow;
import dangod.springboot.entity.EquipmentRepair;
import dangod.springboot.repository.EquipmentBorrowRepository;
import dangod.springboot.repository.EquipmentRepairRepository;
import dangod.springboot.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class EquipmentService {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private EquipmentBorrowRepository equipmentBorrowRepository;

    @Autowired
    private EquipmentRepairRepository equipmentRepairRepository;

    public Equipment addEquipment(Equipment equipment) {
        if (equipmentRepository.findByEquipmentNo(equipment.getEquipmentNo()).isPresent()) {
            throw new BusinessException("器材编号已存在");
        }
        equipment.setStatus("正常");
        return equipmentRepository.save(equipment);
    }

    public Equipment updateEquipment(Integer id, Equipment equipment) {
        Equipment existing = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("器材不存在"));
        existing.setName(equipment.getName());
        existing.setCategory(equipment.getCategory());
        existing.setBrand(equipment.getBrand());
        existing.setModel(equipment.getModel());
        existing.setTotalQuantity(equipment.getTotalQuantity());
        existing.setAvailableQuantity(equipment.getAvailableQuantity());
        existing.setMinStock(equipment.getMinStock());
        existing.setUnit(equipment.getUnit());
        existing.setPrice(equipment.getPrice());
        existing.setPurchaseDate(equipment.getPurchaseDate());
        existing.setLocation(equipment.getLocation());
        existing.setRemark(equipment.getRemark());
        return equipmentRepository.save(existing);
    }

    public void deleteEquipment(Integer id) {
        equipmentRepository.deleteById(id);
    }

    public Equipment getEquipment(Integer id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("器材不存在"));
    }

    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }

    public List<Equipment> getLowStockEquipment() {
        return equipmentRepository.findLowStockEquipment();
    }

    public EquipmentBorrow borrowEquipment(Integer equipmentId, String borrowerType, Integer borrowerId,
                                           String borrowerName, Integer quantity, LocalDate expectedReturnDate, String purpose) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new BusinessException("器材不存在"));
        
        if (equipment.getAvailableQuantity() < quantity) {
            throw new BusinessException("可用库存不足");
        }
        
        EquipmentBorrow borrow = new EquipmentBorrow();
        borrow.setEquipment(equipment);
        borrow.setBorrowerType(borrowerType);
        borrow.setBorrowerId(borrowerId);
        borrow.setBorrowerName(borrowerName);
        borrow.setQuantity(quantity);
        borrow.setBorrowDate(LocalDate.now());
        borrow.setExpectedReturnDate(expectedReturnDate);
        borrow.setPurpose(purpose);
        borrow.setStatus("已借出");
        borrow.setIsOverdue(false);
        
        equipment.setAvailableQuantity(equipment.getAvailableQuantity() - quantity);
        equipmentRepository.save(equipment);
        
        return equipmentBorrowRepository.save(borrow);
    }

    public EquipmentBorrow returnEquipment(Integer borrowId) {
        EquipmentBorrow borrow = equipmentBorrowRepository.findById(borrowId)
                .orElseThrow(() -> new BusinessException("借用记录不存在"));
        
        if ("已归还".equals(borrow.getStatus())) {
            throw new BusinessException("该器材已归还");
        }
        
        Equipment equipment = borrow.getEquipment();
        equipment.setAvailableQuantity(equipment.getAvailableQuantity() + borrow.getQuantity());
        equipmentRepository.save(equipment);
        
        borrow.setActualReturnDate(LocalDate.now());
        borrow.setStatus("已归还");
        borrow.setIsOverdue(borrow.getExpectedReturnDate().isBefore(LocalDate.now()));
        
        return equipmentBorrowRepository.save(borrow);
    }

    public List<EquipmentBorrow> getOverdueBorrows() {
        return equipmentBorrowRepository.findOverdueBorrows(LocalDate.now());
    }

    public List<EquipmentBorrow> getBorrowsDueSoon() {
        return equipmentBorrowRepository.findBorrowsDueSoon(LocalDate.now(), LocalDate.now().plusDays(3));
    }

    public EquipmentRepair reportRepair(Integer equipmentId, String reporter, String problemDescription) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new BusinessException("器材不存在"));
        
        EquipmentRepair repair = new EquipmentRepair();
        repair.setEquipment(equipment);
        repair.setReportDate(LocalDate.now());
        repair.setReporter(reporter);
        repair.setProblemDescription(problemDescription);
        repair.setStatus("待维修");
        
        equipment.setStatus("维修中");
        equipmentRepository.save(equipment);
        
        return equipmentRepairRepository.save(repair);
    }

    public EquipmentRepair completeRepair(Integer repairId, BigDecimal repairCost, String repairResult) {
        EquipmentRepair repair = equipmentRepairRepository.findById(repairId)
                .orElseThrow(() -> new BusinessException("维修记录不存在"));
        
        repair.setRepairCost(repairCost);
        repair.setRepairDate(LocalDate.now());
        repair.setRepairResult(repairResult);
        repair.setStatus("已维修");
        
        Equipment equipment = repair.getEquipment();
        equipment.setStatus("正常");
        equipmentRepository.save(equipment);
        
        return equipmentRepairRepository.save(repair);
    }

    public void checkStockWarning() {
        List<Equipment> lowStockList = equipmentRepository.findLowStockEquipment();
        for (Equipment equipment : lowStockList) {
            System.out.println("库存预警: 器材[" + equipment.getName() + "] 库存不足, 当前可用: " + equipment.getAvailableQuantity());
        }
    }

    public void checkOverdueBorrows() {
        List<EquipmentBorrow> overdueList = getOverdueBorrows();
        for (EquipmentBorrow borrow : overdueList) {
            System.out.println("借用超时提醒: 器材[" + borrow.getEquipment().getName() + "] 借用人: " + borrow.getBorrowerName() + " 应还日期: " + borrow.getExpectedReturnDate());
        }
    }

    public void exportAnnualReport(Integer year, HttpServletResponse response) throws IOException {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        
        List<EquipmentBorrow> borrows = equipmentBorrowRepository.findByDateRange(startDate, endDate);
        String[] headers = {"器材编号", "器材名称", "借用人类型", "借用人", "借用数量", "借用日期", "预计归还日期", "实际归还日期", "借用用途", "状态"};
        List<List<String>> data = new ArrayList<>();
        
        for (EquipmentBorrow borrow : borrows) {
            List<String> row = new ArrayList<>();
            row.add(borrow.getEquipment().getEquipmentNo());
            row.add(borrow.getEquipment().getName());
            row.add(borrow.getBorrowerType());
            row.add(borrow.getBorrowerName());
            row.add(borrow.getQuantity().toString());
            row.add(borrow.getBorrowDate().toString());
            row.add(borrow.getExpectedReturnDate() != null ? borrow.getExpectedReturnDate().toString() : "");
            row.add(borrow.getActualReturnDate() != null ? borrow.getActualReturnDate().toString() : "");
            row.add(borrow.getPurpose() != null ? borrow.getPurpose() : "");
            row.add(borrow.getStatus());
            data.add(row);
        }
        
        ExcelUtil.exportExcel(response, "器材年度使用报告_" + year, headers, data);
    }

    public List<Map<String, Object>> getEquipmentUsageRanking(int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        
        List<Object[]> results = equipmentBorrowRepository.findEquipmentUsageRanking(startDate, endDate);
        List<Map<String, Object>> ranking = new ArrayList<>();
        
        for (Object[] row : results) {
            Integer equipmentId = (Integer) row[0];
            Long borrowCount = (Long) row[1];
            
            Optional<Equipment> equipmentOpt = equipmentRepository.findById(equipmentId);
            if (equipmentOpt.isPresent()) {
                Equipment equipment = equipmentOpt.get();
                Map<String, Object> item = new HashMap<>();
                item.put("equipmentId", equipmentId);
                item.put("equipmentNo", equipment.getEquipmentNo());
                item.put("name", equipment.getName());
                item.put("borrowCount", borrowCount);
                ranking.add(item);
            }
        }
        
        return ranking;
    }

    public Map<String, Object> getEquipmentStatistics() {
        long totalEquipment = equipmentRepository.count();
        long lowStockCount = equipmentRepository.countLowStockEquipment();
        long borrowedCount = equipmentBorrowRepository.findByStatus("已借出").size();
        long repairingCount = equipmentRepairRepository.findByStatus("待维修").size();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEquipment", totalEquipment);
        stats.put("lowStockCount", lowStockCount);
        stats.put("borrowedCount", borrowedCount);
        stats.put("repairingCount", repairingCount);
        
        return stats;
    }
}
