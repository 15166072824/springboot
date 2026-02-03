package dangod.springboot.module.sports.controller;

import dangod.springboot.module.sports.dto.*;
import dangod.springboot.module.sports.service.ExerciseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sports/exercise")
public class ExerciseController {

    @Autowired
    private ExerciseService exerciseService;

    @PostMapping("/record")
    public ResponseEntity<ExerciseRecordDTO> recordExercise(@RequestBody ExerciseRecordDTO dto) {
        ExerciseRecordDTO result = exerciseService.recordExercise(dto);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history/{studentId}")
    public ResponseEntity<List<ExerciseRecordDTO>> getStudentExerciseHistory(
            @PathVariable Long studentId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        List<ExerciseRecordDTO> result = exerciseService.getStudentExerciseHistory(studentId, startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/ranking/daily")
    public ResponseEntity<List<DailyRankDTO>> getDailyRanking(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        List<DailyRankDTO> result = exerciseService.getDailyRanking(date);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/ranking/class/{classId}")
    public ResponseEntity<List<ClassRankDTO>> getClassRanking(
            @PathVariable Long classId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        List<ClassRankDTO> result = exerciseService.getClassRanking(classId, startDate, endDate);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/inactive/class/{classId}")
    public ResponseEntity<List<StudentDTO>> getStudentsWithoutExercise(
            @PathVariable Long classId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        List<StudentDTO> result = exerciseService.getStudentsWithoutExercise(classId, date);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/reminder/class/{classId}")
    public ResponseEntity<Map<String, String>> sendExerciseReminder(
            @PathVariable Long classId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        exerciseService.sendExerciseReminder(classId, date);
        Map<String, String> result = new HashMap<>();
        result.put("message", "运动提醒已发送");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/export/daily")
    public void exportDailyReport(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date,
            HttpServletResponse response) throws IOException {
        exerciseService.exportDailyReport(date, response);
    }

    @GetMapping("/export/class/{classId}")
    public void exportClassDailyReport(
            @PathVariable Long classId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date,
            HttpServletResponse response) throws IOException {
        exerciseService.exportClassDailyReport(classId, date, response);
    }

    @GetMapping("/statistics/daily")
    public ResponseEntity<DailyStatisticsDTO> getDailyStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        DailyStatisticsDTO result = exerciseService.getDailyStatistics(date);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/check-today/{studentId}")
    public ResponseEntity<Map<String, Boolean>> hasExercisedToday(@PathVariable Long studentId) {
        boolean result = exerciseService.hasExercisedToday(studentId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("hasExercised", result);
        return ResponseEntity.ok(response);
    }
}
