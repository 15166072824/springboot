package dangod.springboot.module.sports.service.impl;

import dangod.springboot.module.sports.dto.*;
import dangod.springboot.module.sports.entity.ExerciseRecord;
import dangod.springboot.module.sports.entity.Student;
import dangod.springboot.module.sports.repository.ExerciseRecordRepository;
import dangod.springboot.module.sports.repository.StudentRepository;
import dangod.springboot.module.sports.service.ExerciseService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExerciseServiceImpl implements ExerciseService {

    @Autowired
    private ExerciseRecordRepository exerciseRecordRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    @Transactional
    public ExerciseRecordDTO recordExercise(ExerciseRecordDTO dto) {
        ExerciseRecord record = new ExerciseRecord();
        BeanUtils.copyProperties(dto, record);

        if (record.getExerciseDate() == null) {
            record.setExerciseDate(new Date());
        }

        record.setIsValid(true);

        if (record.getDistance() != null && record.getDuration() != null && record.getDuration() > 0) {
            double paceInMin = record.getDuration() / record.getDistance();
            int paceMin = (int) paceInMin;
            int paceSec = (int) ((paceInMin - paceMin) * 60);
            record.setPace(String.format("%d'%02d\"", paceMin, paceSec));
        }

        ExerciseRecord saved = exerciseRecordRepository.save(record);

        ExerciseRecordDTO result = new ExerciseRecordDTO();
        BeanUtils.copyProperties(saved, result);

        Optional<Student> student = studentRepository.findById(saved.getStudentId());
        if (student.isPresent()) {
            result.setStudentNo(student.get().getStudentNo());
            result.setStudentName(student.get().getName());
            result.setClassName(student.get().getClassName());
        }

        return result;
    }

    @Override
    public List<ExerciseRecordDTO> getStudentExerciseHistory(Long studentId, Date startDate, Date endDate) {
        List<ExerciseRecord> records;
        if (startDate != null && endDate != null) {
            records = exerciseRecordRepository.findByStudentIdAndDateRange(studentId, startDate, endDate);
        } else {
            records = exerciseRecordRepository.findByStudentId(studentId);
        }

        Optional<Student> student = studentRepository.findById(studentId);

        return records.stream().map(record -> {
            ExerciseRecordDTO dto = new ExerciseRecordDTO();
            BeanUtils.copyProperties(record, dto);
            if (student.isPresent()) {
                dto.setStudentNo(student.get().getStudentNo());
                dto.setStudentName(student.get().getName());
                dto.setClassName(student.get().getClassName());
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<DailyRankDTO> getDailyRanking(Date date) {
        if (date == null) {
            date = new Date();
        }

        List<Object[]> rankings = exerciseRecordRepository.findDailyRanking(date);
        List<DailyRankDTO> result = new ArrayList<>();

        int rank = 1;
        for (Object[] obj : rankings) {
            Long studentId = (Long) obj[0];
            Double totalDistance = obj[1] != null ? ((Number) obj[1]).doubleValue() : 0.0;
            Integer totalDuration = obj[2] != null ? ((Number) obj[2]).intValue() : 0;
            Integer exerciseCount = obj[3] != null ? ((Number) obj[3]).intValue() : 0;

            Optional<Student> student = studentRepository.findById(studentId);
            if (student.isPresent()) {
                DailyRankDTO dto = new DailyRankDTO();
                dto.setStudentId(studentId);
                dto.setStudentNo(student.get().getStudentNo());
                dto.setStudentName(student.get().getName());
                dto.setClassName(student.get().getClassName());
                dto.setRank(rank++);
                dto.setTotalDistance(totalDistance);
                dto.setTotalDuration(totalDuration);
                dto.setExerciseCount(exerciseCount);
                if (totalDuration > 0 && totalDistance > 0) {
                    dto.setAveragePace(totalDuration / totalDistance);
                }
                result.add(dto);
            }
        }

        return result;
    }

    @Override
    public List<ClassRankDTO> getClassRanking(Long classId, Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            Calendar cal = Calendar.getInstance();
            endDate = cal.getTime();
            cal.add(Calendar.DAY_OF_MONTH, -7);
            startDate = cal.getTime();
        }

        List<Object[]> rankings = exerciseRecordRepository.findClassRankingByDateRange(classId, startDate, endDate);
        List<ClassRankDTO> result = new ArrayList<>();

        int rank = 1;
        for (Object[] obj : rankings) {
            Long studentId = (Long) obj[0];
            Double totalDistance = obj[1] != null ? ((Number) obj[1]).doubleValue() : 0.0;
            Integer totalDuration = obj[2] != null ? ((Number) obj[2]).intValue() : 0;
            Integer exerciseDays = obj[3] != null ? ((Number) obj[3]).intValue() : 0;

            Optional<Student> student = studentRepository.findById(studentId);
            if (student.isPresent()) {
                ClassRankDTO dto = new ClassRankDTO();
                dto.setStudentId(studentId);
                dto.setStudentNo(student.get().getStudentNo());
                dto.setStudentName(student.get().getName());
                dto.setRank(rank++);
                dto.setTotalDistance(totalDistance);
                dto.setTotalDuration(totalDuration);
                dto.setExerciseDays(exerciseDays);
                if (exerciseDays > 0) {
                    dto.setAverageDistance(totalDistance / exerciseDays);
                }
                result.add(dto);
            }
        }

        return result;
    }

    @Override
    public List<StudentDTO> getStudentsWithoutExercise(Long classId, Date date) {
        if (date == null) {
            date = new Date();
        }

        List<Long> studentIds = exerciseRecordRepository.findStudentsWithoutExercise(classId, date);

        return studentIds.stream().map(id -> {
            Optional<Student> student = studentRepository.findById(id);
            if (student.isPresent()) {
                StudentDTO dto = new StudentDTO();
                BeanUtils.copyProperties(student.get(), dto);
                return dto;
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public void sendExerciseReminder(Long classId, Date date) {
        if (date == null) {
            date = new Date();
        }

        List<StudentDTO> students = getStudentsWithoutExercise(classId, date);

        for (StudentDTO student : students) {
            System.out.println("发送运动提醒给: " + student.getName() + " (" + student.getPhone() + ")");
        }
    }

    @Override
    public void exportDailyReport(Date date, HttpServletResponse response) throws IOException {
        if (date == null) {
            date = new Date();
        }

        DailyStatisticsDTO statistics = getDailyStatistics(date);
        List<DailyRankDTO> rankings = getDailyRanking(date);

        Workbook workbook = new XSSFWorkbook();

        Sheet summarySheet = workbook.createSheet("运动统计");
        createDailySummarySheet(summarySheet, statistics, date);

        Sheet rankingSheet = workbook.createSheet("运动排行榜");
        createDailyRankingSheet(rankingSheet, rankings);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
            URLEncoder.encode("每日运动报告_" + formatDate(date) + ".xlsx", "UTF-8"));

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public void exportClassDailyReport(Long classId, Date date, HttpServletResponse response) throws IOException {
        if (date == null) {
            date = new Date();
        }

        Optional<Student> classStudent = studentRepository.findByClassId(classId).stream().findFirst();
        String className = classStudent.map(Student::getClassName).orElse("未知班级");

        List<ExerciseRecordDTO> records = exerciseRecordRepository.findByClassIdAndDate(classId, date).stream()
            .map(record -> {
                ExerciseRecordDTO dto = new ExerciseRecordDTO();
                BeanUtils.copyProperties(record, dto);
                Optional<Student> student = studentRepository.findById(record.getStudentId());
                if (student.isPresent()) {
                    dto.setStudentNo(student.get().getStudentNo());
                    dto.setStudentName(student.get().getName());
                }
                return dto;
            }).collect(Collectors.toList());

        List<StudentDTO> inactiveStudents = getStudentsWithoutExercise(classId, date);

        Workbook workbook = new XSSFWorkbook();

        Sheet recordSheet = workbook.createSheet("运动记录");
        createExerciseRecordSheet(recordSheet, records);

        Sheet inactiveSheet = workbook.createSheet("未运动学生");
        createInactiveStudentSheet(inactiveSheet, inactiveStudents);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
            URLEncoder.encode(className + "_每日运动报告_" + formatDate(date) + ".xlsx", "UTF-8"));

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public DailyStatisticsDTO getDailyStatistics(Date date) {
        if (date == null) {
            date = new Date();
        }

        DailyStatisticsDTO dto = new DailyStatisticsDTO();
        dto.setDate(date);

        long totalStudents = studentRepository.count();
        long activeStudents = exerciseRecordRepository.countActiveStudents(date);

        dto.setTotalStudents((int) totalStudents);
        dto.setActiveStudents((int) activeStudents);
        dto.setInactiveStudents((int) (totalStudents - activeStudents));
        dto.calculateParticipationRate();

        Double totalDistance = exerciseRecordRepository.sumTotalDistance(date);
        dto.setTotalDistance(totalDistance != null ? totalDistance : 0.0);

        Integer totalDuration = exerciseRecordRepository.sumTotalDuration(date);
        dto.setTotalDuration(totalDuration != null ? totalDuration : 0);

        Double avgDistance = exerciseRecordRepository.calculateAverageDistance(date);
        dto.setAverageDistance(avgDistance != null ? avgDistance : 0.0);

        List<DailyRankDTO> rankings = getDailyRanking(date);
        if (!rankings.isEmpty()) {
            dto.setMaxDistance(rankings.get(0).getTotalDistance());
            dto.setTopStudentName(rankings.get(0).getStudentName());
        }

        return dto;
    }

    @Override
    public boolean hasExercisedToday(Long studentId) {
        return exerciseRecordRepository.existsByStudentIdAndExerciseDateAndIsValid(studentId, new Date(), true);
    }

    private void createDailySummarySheet(Sheet sheet, DailyStatisticsDTO stats, Date date) {
        Row row0 = sheet.createRow(0);
        row0.createCell(0).setCellValue("日期");
        row0.createCell(1).setCellValue(formatDate(date));

        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("总人数");
        row1.createCell(1).setCellValue(stats.getTotalStudents());

        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("运动人数");
        row2.createCell(1).setCellValue(stats.getActiveStudents());

        Row row3 = sheet.createRow(3);
        row3.createCell(0).setCellValue("未运动人数");
        row3.createCell(1).setCellValue(stats.getInactiveStudents());

        Row row4 = sheet.createRow(4);
        row4.createCell(0).setCellValue("参与率");
        row4.createCell(1).setCellValue(String.format("%.2f%%", stats.getParticipationRate()));

        Row row5 = sheet.createRow(5);
        row5.createCell(0).setCellValue("总里程(km)");
        row5.createCell(1).setCellValue(stats.getTotalDistance());

        Row row6 = sheet.createRow(6);
        row6.createCell(0).setCellValue("总时长(分钟)");
        row6.createCell(1).setCellValue(stats.getTotalDuration() != null ? stats.getTotalDuration() : 0);

        Row row7 = sheet.createRow(7);
        row7.createCell(0).setCellValue("平均里程(km)");
        row7.createCell(1).setCellValue(stats.getAverageDistance());

        Row row8 = sheet.createRow(8);
        row8.createCell(0).setCellValue("最高里程(km)");
        row8.createCell(1).setCellValue(stats.getMaxDistance() != null ? stats.getMaxDistance() : 0);

        Row row9 = sheet.createRow(9);
        row9.createCell(0).setCellValue("运动之星");
        row9.createCell(1).setCellValue(stats.getTopStudentName() != null ? stats.getTopStudentName() : "-");
    }

    private void createDailyRankingSheet(Sheet sheet, List<DailyRankDTO> rankings) {
        String[] headers = {"排名", "学号", "姓名", "班级", "总里程(km)", "总时长(分钟)", "运动次数", "平均配速"};

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (DailyRankDTO dto : rankings) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(dto.getRank());
            row.createCell(1).setCellValue(dto.getStudentNo());
            row.createCell(2).setCellValue(dto.getStudentName());
            row.createCell(3).setCellValue(dto.getClassName());
            row.createCell(4).setCellValue(dto.getTotalDistance());
            row.createCell(5).setCellValue(dto.getTotalDuration());
            row.createCell(6).setCellValue(dto.getExerciseCount());
            row.createCell(7).setCellValue(dto.getAveragePace() != null ? String.format("%.2f", dto.getAveragePace()) : "-");
        }
    }

    private void createExerciseRecordSheet(Sheet sheet, List<ExerciseRecordDTO> records) {
        String[] headers = {"学号", "姓名", "运动类型", "距离(km)", "时长(分钟)", "消耗卡路里", "配速", "地点"};

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (ExerciseRecordDTO dto : records) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(dto.getStudentNo());
            row.createCell(1).setCellValue(dto.getStudentName());
            row.createCell(2).setCellValue(dto.getExerciseType());
            row.createCell(3).setCellValue(dto.getDistance());
            row.createCell(4).setCellValue(dto.getDuration());
            row.createCell(5).setCellValue(dto.getCalories() != null ? dto.getCalories() : 0);
            row.createCell(6).setCellValue(dto.getPace());
            row.createCell(7).setCellValue(dto.getLocation());
        }
    }

    private void createInactiveStudentSheet(Sheet sheet, List<StudentDTO> students) {
        String[] headers = {"学号", "姓名", "性别", "班级", "联系电话"};

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (StudentDTO dto : students) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(dto.getStudentNo());
            row.createCell(1).setCellValue(dto.getName());
            row.createCell(2).setCellValue(dto.getGender());
            row.createCell(3).setCellValue(dto.getClassName());
            row.createCell(4).setCellValue(dto.getPhone());
        }
    }

    private String formatDate(Date date) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
        return sdf.format(date);
    }
}
