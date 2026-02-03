package dangod.springboot.module.sports.controller;

import dangod.springboot.module.sports.dto.*;
import dangod.springboot.module.sports.service.PhysicalTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sports/physical-test")
public class PhysicalTestController {

    @Autowired
    private PhysicalTestService physicalTestService;

    @PostMapping("/import")
    public ResponseEntity<ImportResultDTO> importFromExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("semester") String semester) {
        ImportResultDTO result = physicalTestService.importFromExcel(file, semester);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<PhysicalTestDTO> savePhysicalTest(@RequestBody PhysicalTestDTO dto) {
        PhysicalTestDTO result = physicalTestService.savePhysicalTest(dto);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<PhysicalTestDTO>> getByStudentId(@PathVariable Long studentId) {
        List<PhysicalTestDTO> result = physicalTestService.getByStudentId(studentId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/student/{studentId}/semester/{semester}")
    public ResponseEntity<PhysicalTestDTO> getByStudentAndSemester(
            @PathVariable Long studentId,
            @PathVariable String semester) {
        PhysicalTestDTO result = physicalTestService.getByStudentAndSemester(studentId, semester);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/class/{classId}/semester/{semester}")
    public ResponseEntity<List<PhysicalTestDTO>> getByClassAndSemester(
            @PathVariable Long classId,
            @PathVariable String semester) {
        List<PhysicalTestDTO> result = physicalTestService.getByClassAndSemester(classId, semester);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/report/class/{classId}")
    public ResponseEntity<PassRateReportDTO> generatePassRateReport(
            @PathVariable Long classId,
            @RequestParam String semester) {
        PassRateReportDTO result = physicalTestService.generatePassRateReport(classId, semester);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/report/grade/{grade}")
    public ResponseEntity<List<PassRateReportDTO>> generateGradePassRateReport(
            @PathVariable String grade,
            @RequestParam String semester) {
        List<PassRateReportDTO> result = physicalTestService.generateGradePassRateReport(grade, semester);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/mark-weak")
    public ResponseEntity<Map<String, String>> markWeakStudents(@RequestParam String semester) {
        physicalTestService.markWeakStudents(semester);
        Map<String, String> result = new HashMap<>();
        result.put("message", "体弱学生标记完成");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/weak-students")
    public ResponseEntity<List<WeakStudentDTO>> getWeakStudents(@RequestParam String semester) {
        List<WeakStudentDTO> result = physicalTestService.getWeakStudents(semester);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/export/class/{classId}")
    public void exportClassReport(
            @PathVariable Long classId,
            @RequestParam String semester,
            HttpServletResponse response) throws IOException {
        physicalTestService.exportClassReport(classId, semester, response);
    }

    @PostMapping("/calculate-grade")
    public ResponseEntity<PhysicalTestDTO> calculateGrade(@RequestBody PhysicalTestDTO dto) {
        PhysicalTestDTO result = physicalTestService.calculateGrade(dto);
        return ResponseEntity.ok(result);
    }
}
