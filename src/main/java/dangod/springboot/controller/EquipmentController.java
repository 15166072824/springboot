package dangod.springboot.controller;

import dangod.springboot.common.Result;
import dangod.springboot.entity.Equipment;
import dangod.springboot.entity.EquipmentBorrow;
import dangod.springboot.entity.EquipmentRepair;
import dangod.springboot.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @PostMapping
    public Result<Equipment> addEquipment(@RequestBody Equipment equipment) {
        Equipment saved = equipmentService.addEquipment(equipment);
        return Result.success(saved);
    }

    @PutMapping("/{id}")
    public Result<Equipment> updateEquipment(@PathVariable Integer id, @RequestBody Equipment equipment) {
        Equipment updated = equipmentService.updateEquipment(id, equipment);
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteEquipment(@PathVariable Integer id) {
        equipmentService.deleteEquipment(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    public Result<Equipment> getEquipment(@PathVariable Integer id) {
        Equipment equipment = equipmentService.getEquipment(id);
        return Result.success(equipment);
    }

    @GetMapping
    public Result<List<Equipment>> getAllEquipment() {
        List<Equipment> equipmentList = equipmentService.getAllEquipment();
        return Result.success(equipmentList);
    }

    @GetMapping("/low-stock")
    public Result<List<Equipment>> getLowStockEquipment() {
        List<Equipment> equipmentList = equipmentService.getLowStockEquipment();
        return Result.success(equipmentList);
    }

    @PostMapping("/borrow")
    public Result<EquipmentBorrow> borrowEquipment(@RequestParam("equipmentId") Integer equipmentId,
                                                   @RequestParam("borrowerType") String borrowerType,
                                                   @RequestParam("borrowerId") Integer borrowerId,
                                                   @RequestParam("borrowerName") String borrowerName,
                                                   @RequestParam("quantity") Integer quantity,
                                                   @RequestParam("expectedReturnDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate expectedReturnDate,
                                                   @RequestParam(value = "purpose", required = false) String purpose) {
        EquipmentBorrow borrow = equipmentService.borrowEquipment(equipmentId, borrowerType, borrowerId, borrowerName, quantity, expectedReturnDate, purpose);
        return Result.success(borrow);
    }

    @PostMapping("/return/{borrowId}")
    public Result<EquipmentBorrow> returnEquipment(@PathVariable Integer borrowId) {
        EquipmentBorrow borrow = equipmentService.returnEquipment(borrowId);
        return Result.success(borrow);
    }

    @GetMapping("/overdue")
    public Result<List<EquipmentBorrow>> getOverdueBorrows() {
        List<EquipmentBorrow> borrows = equipmentService.getOverdueBorrows();
        return Result.success(borrows);
    }

    @GetMapping("/due-soon")
    public Result<List<EquipmentBorrow>> getBorrowsDueSoon() {
        List<EquipmentBorrow> borrows = equipmentService.getBorrowsDueSoon();
        return Result.success(borrows);
    }

    @PostMapping("/repair/report")
    public Result<EquipmentRepair> reportRepair(@RequestParam("equipmentId") Integer equipmentId,
                                                @RequestParam("reporter") String reporter,
                                                @RequestParam("problemDescription") String problemDescription) {
        EquipmentRepair repair = equipmentService.reportRepair(equipmentId, reporter, problemDescription);
        return Result.success(repair);
    }

    @PostMapping("/repair/complete/{repairId}")
    public Result<EquipmentRepair> completeRepair(@PathVariable Integer repairId,
                                                  @RequestParam(value = "repairCost", required = false) BigDecimal repairCost,
                                                  @RequestParam(value = "repairResult", required = false) String repairResult) {
        EquipmentRepair repair = equipmentService.completeRepair(repairId, repairCost, repairResult);
        return Result.success(repair);
    }

    @PostMapping("/check-stock-warning")
    public Result<?> checkStockWarning() {
        equipmentService.checkStockWarning();
        return Result.success("库存检查完成");
    }

    @PostMapping("/check-overdue")
    public Result<?> checkOverdueBorrows() {
        equipmentService.checkOverdueBorrows();
        return Result.success("逾期检查完成");
    }

    @GetMapping("/export-annual-report")
    public void exportAnnualReport(@RequestParam("year") Integer year, HttpServletResponse response) {
        try {
            equipmentService.exportAnnualReport(year, response);
        } catch (IOException e) {
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @GetMapping("/usage-ranking")
    public Result<List<Map<String, Object>>> getEquipmentUsageRanking(@RequestParam("year") Integer year) {
        List<Map<String, Object>> ranking = equipmentService.getEquipmentUsageRanking(year);
        return Result.success(ranking);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getEquipmentStatistics() {
        Map<String, Object> stats = equipmentService.getEquipmentStatistics();
        return Result.success(stats);
    }
}
