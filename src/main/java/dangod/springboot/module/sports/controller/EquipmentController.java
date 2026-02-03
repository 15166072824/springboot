package dangod.springboot.module.sports.controller;

import dangod.springboot.module.sports.dto.*;
import dangod.springboot.module.sports.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sports/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @PostMapping
    public ResponseEntity<EquipmentDTO> addEquipment(@RequestBody EquipmentDTO dto) {
        EquipmentDTO result = equipmentService.addEquipment(dto);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentDTO> updateEquipment(@PathVariable Long id, @RequestBody EquipmentDTO dto) {
        EquipmentDTO result = equipmentService.updateEquipment(id, dto);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentDTO> getEquipmentById(@PathVariable Long id) {
        EquipmentDTO result = equipmentService.getEquipmentById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<List<EquipmentDTO>> getAllEquipment() {
        List<EquipmentDTO> result = equipmentService.getAllEquipment();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<EquipmentDTO>> getEquipmentByCategory(@PathVariable String category) {
        List<EquipmentDTO> result = equipmentService.getEquipmentByCategory(category);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<EquipmentDTO>> getLowStockEquipment() {
        List<EquipmentDTO> result = equipmentService.getLowStockEquipment();
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        Map<String, String> result = new HashMap<>();
        result.put("message", "器材删除成功");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/borrow")
    public ResponseEntity<EquipmentBorrowDTO> borrowEquipment(@RequestBody EquipmentBorrowDTO dto) {
        EquipmentBorrowDTO result = equipmentService.borrowEquipment(dto);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/return/{borrowId}")
    public ResponseEntity<EquipmentBorrowDTO> returnEquipment(@PathVariable Long borrowId) {
        EquipmentBorrowDTO result = equipmentService.returnEquipment(borrowId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{equipmentId}/borrow-records")
    public ResponseEntity<List<EquipmentBorrowDTO>> getBorrowRecords(@PathVariable Long equipmentId) {
        List<EquipmentBorrowDTO> result = equipmentService.getBorrowRecords(equipmentId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/student/{studentId}/borrow-records")
    public ResponseEntity<List<EquipmentBorrowDTO>> getStudentBorrowRecords(@PathVariable Long studentId) {
        List<EquipmentBorrowDTO> result = equipmentService.getStudentBorrowRecords(studentId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<EquipmentBorrowDTO>> getOverdueBorrows() {
        List<EquipmentBorrowDTO> result = equipmentService.getOverdueBorrows();
        return ResponseEntity.ok(result);
    }

    @PostMapping("/check-overdue")
    public ResponseEntity<Map<String, String>> checkOverdueBorrows() {
        equipmentService.checkOverdueBorrows();
        Map<String, String> result = new HashMap<>();
        result.put("message", "逾期检查完成");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/send-overdue-reminder")
    public ResponseEntity<Map<String, String>> sendOverdueReminder() {
        equipmentService.sendOverdueReminder();
        Map<String, String> result = new HashMap<>();
        result.put("message", "逾期提醒已发送");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/repair")
    public ResponseEntity<EquipmentRepairDTO> reportRepair(@RequestBody EquipmentRepairDTO dto) {
        EquipmentRepairDTO result = equipmentService.reportRepair(dto);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/repair/{repairId}/handle")
    public ResponseEntity<EquipmentRepairDTO> handleRepair(
            @PathVariable Long repairId,
            @RequestParam String handler,
            @RequestParam String result,
            @RequestParam(required = false) Double cost) {
        EquipmentRepairDTO repairResult = equipmentService.handleRepair(repairId, handler, result, cost);
        return ResponseEntity.ok(repairResult);
    }

    @GetMapping("/{equipmentId}/repair-records")
    public ResponseEntity<List<EquipmentRepairDTO>> getRepairRecords(@PathVariable Long equipmentId) {
        List<EquipmentRepairDTO> result = equipmentService.getRepairRecords(equipmentId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/repairs/pending")
    public ResponseEntity<List<EquipmentRepairDTO>> getPendingRepairs() {
        List<EquipmentRepairDTO> result = equipmentService.getPendingRepairs();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/export/annual-report")
    public void exportAnnualReport(@RequestParam int year, HttpServletResponse response) throws IOException {
        equipmentService.exportAnnualReport(year, response);
    }

    @GetMapping("/statistics")
    public ResponseEntity<EquipmentStatisticsDTO> getEquipmentStatistics() {
        EquipmentStatisticsDTO result = equipmentService.getEquipmentStatistics();
        return ResponseEntity.ok(result);
    }
}
