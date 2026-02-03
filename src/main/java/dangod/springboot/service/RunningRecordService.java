package dangod.springboot.service;

import dangod.springboot.common.BusinessException;
import dangod.springboot.common.ExcelUtil;
import dangod.springboot.entity.RunningRecord;
import dangod.springboot.entity.Student;
import dangod.springboot.repository.RunningRecordRepository;
import dangod.springboot.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RunningRecordService {

    @Autowired
    private RunningRecordRepository runningRecordRepository;

    @Autowired
    private StudentRepository studentRepository;

    public RunningRecord clockIn(Integer studentId, BigDecimal distance, Integer duration, String location) {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (!studentOpt.isPresent()) {
            throw new BusinessException("学生不存在");
        }
        Student student = studentOpt.get();
        
        LocalDate today = LocalDate.now();
        Optional<RunningRecord> existingRecord = runningRecordRepository.findByStudentIdAndRecordDate(studentId, today);
        if (existingRecord.isPresent()) {
            throw new BusinessException("今日已打卡");
        }

        RunningRecord record = new RunningRecord();
        record.setStudent(student);
        record.setRecordDate(today);
        record.setDistance(distance);
        record.setDuration(duration);
        record.setStartTime(LocalDateTime.now());
        record.setEndTime(LocalDateTime.now().plusSeconds(duration));
        record.setLocation(location);
        record.setStatus("已完成");
        
        return runningRecordRepository.save(record);
    }

    public List<RunningRecord> getRecordsByDate(LocalDate date) {
        return runningRecordRepository.findByRecordDate(date);
    }

    public List<Map<String, Object>> getClassRanking(Integer classId, LocalDate startDate, LocalDate endDate) {
        List<Object[]> results = runningRecordRepository.findStudentDistanceRanking(startDate, endDate);
        List<Map<String, Object>> ranking = new ArrayList<>();
        
        for (Object[] row : results) {
            Integer studentId = (Integer) row[0];
            BigDecimal totalDistance = (BigDecimal) row[1];
            
            Optional<Student> studentOpt = studentRepository.findById(studentId);
            if (studentOpt.isPresent()) {
                Student student = studentOpt.get();
                if (classId == null || (student.getClazz() != null && student.getClazz().getId().equals(classId))) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("studentId", studentId);
                    item.put("studentNo", student.getStudentNo());
                    item.put("name", student.getName());
                    item.put("className", student.getClazz() != null ? student.getClazz().getClassName() : "");
                    item.put("totalDistance", totalDistance);
                    ranking.add(item);
                }
            }
        }
        
        return ranking;
    }

    public List<Map<String, Object>> getOverallClassRanking(LocalDate startDate, LocalDate endDate) {
        List<Object[]> results = runningRecordRepository.findClassDistanceRanking(startDate, endDate);
        List<Map<String, Object>> ranking = new ArrayList<>();
        
        for (Object[] row : results) {
            Integer classId = (Integer) row[0];
            BigDecimal totalDistance = (BigDecimal) row[1];
            
            Map<String, Object> item = new HashMap<>();
            item.put("classId", classId);
            item.put("totalDistance", totalDistance);
            ranking.add(item);
        }
        
        return ranking;
    }

    public List<Student> getStudentsNotExercised(LocalDate date, Integer classId) {
        List<Integer> exercisedStudentIds = runningRecordRepository.findStudentIdsExercisedOnDate(date);
        List<Student> allStudents = studentRepository.findByIsWeakTrueAndIsDeletedFalse();
        
        if (classId != null) {
            allStudents = allStudents.stream()
                    .filter(s -> s.getClazz() != null && s.getClazz().getId().equals(classId))
                    .collect(Collectors.toList());
        }
        
        return allStudents.stream()
                .filter(s -> !exercisedStudentIds.contains(s.getId()))
                .collect(Collectors.toList());
    }

    public void sendReminder(LocalDate date, Integer classId) {
        List<Student> students = getStudentsNotExercised(date, classId);
        for (Student student : students) {
            System.out.println("提醒学生: " + student.getName() + " 今日未完成运动打卡");
        }
    }

    public void exportDailyReport(LocalDate date, HttpServletResponse response) throws IOException {
        List<RunningRecord> records = runningRecordRepository.findByRecordDate(date);
        String[] headers = {"学号", "姓名", "班级", "运动距离(km)", "运动时长(秒)", "运动地点", "状态"};
        List<List<String>> data = new ArrayList<>();
        
        for (RunningRecord record : records) {
            List<String> row = new ArrayList<>();
            row.add(record.getStudent().getStudentNo());
            row.add(record.getStudent().getName());
            row.add(record.getStudent().getClazz() != null ? record.getStudent().getClazz().getClassName() : "");
            row.add(record.getDistance() != null ? record.getDistance().toString() : "");
            row.add(record.getDuration() != null ? record.getDuration().toString() : "");
            row.add(record.getLocation() != null ? record.getLocation() : "");
            row.add(record.getStatus() != null ? record.getStatus() : "");
            data.add(row);
        }
        
        ExcelUtil.exportExcel(response, "每日运动报告_" + date, headers, data);
    }

    public Map<String, Object> getDailyStatistics(LocalDate date) {
        Long exercisedCount = runningRecordRepository.countStudentsExercisedOnDate(date);
        long totalStudents = studentRepository.count();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("exercisedCount", exercisedCount);
        stats.put("totalStudents", totalStudents);
        stats.put("exerciseRate", totalStudents > 0 ? String.format("%.2f%%", exercisedCount * 100.0 / totalStudents) : "0%");
        stats.put("notExercisedCount", totalStudents - exercisedCount);
        
        return stats;
    }
}
