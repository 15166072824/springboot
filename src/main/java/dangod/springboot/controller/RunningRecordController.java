package dangod.springboot.controller;

import dangod.springboot.common.Result;
import dangod.springboot.entity.RunningRecord;
import dangod.springboot.entity.Student;
import dangod.springboot.service.RunningRecordService;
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
@RequestMapping("/api/running")
public class RunningRecordController {

    @Autowired
    private RunningRecordService runningRecordService;

    @PostMapping("/clock-in")
    public Result<RunningRecord> clockIn(@RequestParam("studentId") Integer studentId,
                                         @RequestParam("distance") BigDecimal distance,
                                         @RequestParam("duration") Integer duration,
                                         @RequestParam(value = "location", required = false) String location) {
        RunningRecord record = runningRecordService.clockIn(studentId, distance, duration, location);
        return Result.success(record);
    }

    @GetMapping("/records")
    public Result<List<RunningRecord>> getRecordsByDate(
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<RunningRecord> records = runningRecordService.getRecordsByDate(date);
        return Result.success(records);
    }

    @GetMapping("/class-ranking")
    public Result<List<Map<String, Object>>> getClassRanking(
            @RequestParam(value = "classId", required = false) Integer classId,
            @RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Map<String, Object>> ranking = runningRecordService.getClassRanking(classId, startDate, endDate);
        return Result.success(ranking);
    }

    @GetMapping("/overall-class-ranking")
    public Result<List<Map<String, Object>>> getOverallClassRanking(
            @RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Map<String, Object>> ranking = runningRecordService.getOverallClassRanking(startDate, endDate);
        return Result.success(ranking);
    }

    @GetMapping("/not-exercised")
    public Result<List<Student>> getStudentsNotExercised(
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam(value = "classId", required = false) Integer classId) {
        List<Student> students = runningRecordService.getStudentsNotExercised(date, classId);
        return Result.success(students);
    }

    @PostMapping("/send-reminder")
    public Result<?> sendReminder(
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam(value = "classId", required = false) Integer classId) {
        runningRecordService.sendReminder(date, classId);
        return Result.success("提醒已发送");
    }

    @GetMapping("/export-daily-report")
    public void exportDailyReport(
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            HttpServletResponse response) {
        try {
            runningRecordService.exportDailyReport(date, response);
        } catch (IOException e) {
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @GetMapping("/daily-statistics")
    public Result<Map<String, Object>> getDailyStatistics(
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        Map<String, Object> stats = runningRecordService.getDailyStatistics(date);
        return Result.success(stats);
    }
}
