package dangod.springboot.module.sports.service.impl;

import dangod.springboot.module.sports.dto.*;
import dangod.springboot.module.sports.entity.PhysicalTest;
import dangod.springboot.module.sports.entity.Student;
import dangod.springboot.module.sports.enums.PhysicalTestGrade;
import dangod.springboot.module.sports.repository.PhysicalTestRepository;
import dangod.springboot.module.sports.repository.StudentRepository;
import dangod.springboot.module.sports.service.PhysicalTestService;
import dangod.springboot.module.sports.util.ExcelUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PhysicalTestServiceImpl implements PhysicalTestService {
    
    @Autowired
    private PhysicalTestRepository physicalTestRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Override
    @Transactional
    public ImportResultDTO importFromExcel(MultipartFile file, String semester) {
        ImportResultDTO result = new ImportResultDTO();
        
        try {
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            
            int totalCount = 0;
            int successCount = 0;
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                totalCount++;
                
                try {
                    String studentNo = ExcelUtil.getCellStringValue(row.getCell(0));
                    Optional<Student> studentOpt = studentRepository.findByStudentNo(studentNo);
                    
                    if (!studentOpt.isPresent()) {
                        result.addErrorMessage("第" + (i + 1) + "行: 学号" + studentNo + "不存在");
                        continue;
                    }
                    
                    Student student = studentOpt.get();
                    PhysicalTestDTO dto = new PhysicalTestDTO();
                    dto.setStudentId(student.getId());
                    dto.setSemester(semester);
                    dto.setTestDate(new Date());
                    
                    dto.setHeight(ExcelUtil.getCellNumericValue(row.getCell(2)));
                    dto.setWeight(ExcelUtil.getCellNumericValue(row.getCell(3)));
                    dto.setVitalCapacity(ExcelUtil.getCellIntValue(row.getCell(4)));
                    dto.setRun50m(ExcelUtil.getCellNumericValue(row.getCell(5)));
                    dto.setSitAndReach(ExcelUtil.getCellNumericValue(row.getCell(6)));
                    dto.setStandingLongJump(ExcelUtil.getCellNumericValue(row.getCell(7)));
                    
                    if ("女".equals(student.getGender())) {
                        dto.setRun800m(ExcelUtil.getCellStringValue(row.getCell(8)));
                        dto.setSitUps(ExcelUtil.getCellIntValue(row.getCell(9)));
                    } else {
                        dto.setRun1000m(ExcelUtil.getCellStringValue(row.getCell(8)));
                        dto.setPullUps(ExcelUtil.getCellIntValue(row.getCell(9)));
                    }
                    
                    savePhysicalTest(dto);
                    successCount++;
                    
                } catch (Exception e) {
                    result.addErrorMessage("第" + (i + 1) + "行: " + e.getMessage());
                }
            }
            
            workbook.close();
            
            result.setSuccess(failCount == 0);
            result.setTotalCount(totalCount);
            result.setSuccessCount(successCount);
            result.setFailCount(totalCount - successCount);
            
        } catch (IOException e) {
            result.setSuccess(false);
            result.addErrorMessage("文件读取失败: " + e.getMessage());
        }
        
        return result;
    }
    
    @Override
    @Transactional
    public PhysicalTestDTO savePhysicalTest(PhysicalTestDTO dto) {
        PhysicalTest physicalTest = new PhysicalTest();
        BeanUtils.copyProperties(dto, physicalTest);
        
        if (dto.getHeight() != null && dto.getWeight() != null) {
            physicalTest.setBmi(dto.getWeight() / (dto.getHeight() * dto.getHeight()));
        }
        
        physicalTest = calculateScoreAndGrade(physicalTest);
        
        Optional<PhysicalTest> existing = physicalTestRepository.findByStudentIdAndSemester(dto.getStudentId(), dto.getSemester());
        if (existing.isPresent()) {
            physicalTest.setId(existing.get().getId());
        }
        
        PhysicalTest saved = physicalTestRepository.save(physicalTest);
        
        PhysicalTestDTO result = new PhysicalTestDTO();
        BeanUtils.copyProperties(saved, result);
        return result;
    }
    
    private PhysicalTest calculateScoreAndGrade(PhysicalTest test) {
        double totalScore = 0;
        int itemCount = 0;
        
        if (test.getBmi() != null) {
            totalScore += calculateBmiScore(test.getBmi());
            itemCount++;
        }
        if (test.getVitalCapacity() != null) {
            totalScore += calculateVitalCapacityScore(test.getVitalCapacity());
            itemCount++;
        }
        if (test.getRun50m() != null) {
            totalScore += calculateRun50mScore(test.getRun50m());
            itemCount++;
        }
        if (test.getSitAndReach() != null) {
            totalScore += calculateSitAndReachScore(test.getSitAndReach());
            itemCount++;
        }
        if (test.getStandingLongJump() != null) {
            totalScore += calculateLongJumpScore(test.getStandingLongJump());
            itemCount++;
        }
        if (test.getRun800m() != null) {
            totalScore += calculateRunScore(test.getRun800m());
            itemCount++;
        }
        if (test.getRun1000m() != null) {
            totalScore += calculateRunScore(test.getRun1000m());
            itemCount++;
        }
        if (test.getSitUps() != null) {
            totalScore += calculateSitUpsScore(test.getSitUps());
            itemCount++;
        }
        if (test.getPullUps() != null) {
            totalScore += calculatePullUpsScore(test.getPullUps());
            itemCount++;
        }
        
        if (itemCount > 0) {
            test.setTotalScore(totalScore / itemCount * 10);
            PhysicalTestGrade grade = PhysicalTestGrade.fromScore(test.getTotalScore());
            test.setGrade(grade.name());
            test.setIsPassed(test.getTotalScore() >= 60);
        }
        
        return test;
    }
    
    private double calculateBmiScore(Double bmi) {
        if (bmi >= 18.5 && bmi <= 23.9) return 10;
        if (bmi >= 17.0 && bmi < 18.5) return 8;
        if (bmi > 23.9 && bmi <= 27.9) return 8;
        return 6;
    }
    
    private double calculateVitalCapacityScore(Integer capacity) {
        if (capacity >= 4000) return 10;
        if (capacity >= 3500) return 8;
        if (capacity >= 3000) return 6;
        return 4;
    }
    
    private double calculateRun50mScore(Double time) {
        if (time <= 7.0) return 10;
        if (time <= 7.5) return 8;
        if (time <= 8.0) return 6;
        return 4;
    }
    
    private double calculateSitAndReachScore(Double distance) {
        if (distance >= 20) return 10;
        if (distance >= 15) return 8;
        if (distance >= 10) return 6;
        return 4;
    }
    
    private double calculateLongJumpScore(Double distance) {
        if (distance >= 2.5) return 10;
        if (distance >= 2.2) return 8;
        if (distance >= 1.9) return 6;
        return 4;
    }
    
    private double calculateRunScore(String timeStr) {
        try {
            String[] parts = timeStr.split("[:']");
            int minutes = Integer.parseInt(parts[0]);
            int seconds = Integer.parseInt(parts[1]);
            int totalSeconds = minutes * 60 + seconds;
            
            if (totalSeconds <= 240) return 10;
            if (totalSeconds <= 270) return 8;
            if (totalSeconds <= 300) return 6;
            return 4;
        } catch (Exception e) {
            return 0;
        }
    }
    
    private double calculateSitUpsScore(Integer count) {
        if (count >= 50) return 10;
        if (count >= 40) return 8;
        if (count >= 30) return 6;
        return 4;
    }
    
    private double calculatePullUpsScore(Integer count) {
        if (count >= 15) return 10;
        if (count >= 10) return 8;
        if (count >= 5) return 6;
        return 4;
    }
    
    @Override
    public PhysicalTestDTO getByStudentAndSemester(Long studentId, String semester) {
        Optional<PhysicalTest> optional = physicalTestRepository.findByStudentIdAndSemester(studentId, semester);
        if (optional.isPresent()) {
            PhysicalTestDTO dto = new PhysicalTestDTO();
            BeanUtils.copyProperties(optional.get(), dto);
            return dto;
        }
        return null;
    }
    
    @Override
    public List<PhysicalTestDTO> getByStudentId(Long studentId) {
        return physicalTestRepository.findByStudentId(studentId).stream().map(test -> {
            PhysicalTestDTO dto = new PhysicalTestDTO();
            BeanUtils.copyProperties(test, dto);
            return dto;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<PhysicalTestDTO> getByClassAndSemester(Long classId, String semester) {
        return physicalTestRepository.findByClassIdAndSemester(classId, semester).stream().map(test -> {
            PhysicalTestDTO dto = new PhysicalTestDTO();
            BeanUtils.copyProperties(test, dto);
            
            Optional<Student> student = studentRepository.findById(test.getStudentId());
            if (student.isPresent()) {
                dto.setStudentNo(student.get().getStudentNo());
                dto.setStudentName(student.get().getName());
                dto.setClassName(student.get().getClassName());
            }
            
            return dto;
        }).collect(Collectors.toList());
    }
    
    @Override
    public PassRateReportDTO generatePassRateReport(Long classId, String semester) {
        PassRateReportDTO report = new PassRateReportDTO();
        report.setClassId(classId);
        report.setSemester(semester);
        
        List<Student> students = studentRepository.findByClassId(classId);
        if (!students.isEmpty()) {
            report.setClassName(students.get(0).getClassName());
            report.setGrade(students.get(0).getGrade());
        }
        
        long totalCount = studentRepository.countByClassId(classId);
        long passedCount = physicalTestRepository.countPassedByClassIdAndSemester(classId, semester);
        
        report.setTotalStudents((int) totalCount);
        report.setPassedStudents((int) passedCount);
        report.setFailedStudents((int) (totalCount - passedCount));
        report.calculatePassRate();
        
        Double avgScore = physicalTestRepository.calculateAverageScoreByClassAndSemester(classId, semester);
        report.setAverageScore(avgScore != null ? avgScore : 0);
        
        List<Object[]> gradeDist = physicalTestRepository.countGradeDistributionByClassAndSemester(classId, semester);
        for (Object[] obj : gradeDist) {
            String grade = (String) obj[0];
            Long count = (Long) obj[1];
            report.addGradeCount(grade, count.intValue());
        }
        
        return report;
    }
    
    @Override
    public List<PassRateReportDTO> generateGradePassRateReport(String grade, String semester) {
        List<Student> students = studentRepository.findByGrade(grade);
        
        return students.stream()
            .collect(Collectors.groupingBy(Student::getClassId))
            .keySet()
            .stream()
            .map(classId -> generatePassRateReport(classId, semester))
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void markWeakStudents(String semester) {
        List<PhysicalTest> weakTests = physicalTestRepository.findWeakStudents();
        
        for (PhysicalTest test : weakTests) {
            if (test.getSemester().equals(semester)) {
                StringBuilder reason = new StringBuilder();
                if (test.getBmi() != null && (test.getBmi() < 18.5 || test.getBmi() > 28)) {
                    reason.append("BMI异常(").append(String.format("%.1f", test.getBmi())).append("); ");
                }
                if (test.getTotalScore() != null && test.getTotalScore() < 60) {
                    reason.append("体测总分不及格(").append(String.format("%.1f", test.getTotalScore())).append("); ");
                }
                
                studentRepository.updateWeakStatus(test.getStudentId(), true, reason.toString());
            }
        }
    }
    
    @Override
    public List<WeakStudentDTO> getWeakStudents(String semester) {
        List<Student> weakStudents = studentRepository.findByIsWeak(true);
        List<WeakStudentDTO> result = new ArrayList<>();
        
        for (Student student : weakStudents) {
            Optional<PhysicalTest> testOpt = physicalTestRepository.findByStudentIdAndSemester(student.getId(), semester);
            if (testOpt.isPresent()) {
                PhysicalTest test = testOpt.get();
                WeakStudentDTO dto = new WeakStudentDTO();
                dto.setStudentId(student.getId());
                dto.setStudentNo(student.getStudentNo());
                dto.setStudentName(student.getName());
                dto.setClassName(student.getClassName());
                dto.setGender(student.getGender());
                dto.setBmi(test.getBmi());
                dto.setTotalScore(test.getTotalScore());
                dto.setWeakReason(student.getWeakReason());
                dto.setSemester(semester);
                result.add(dto);
            }
        }
        
        return result;
    }
    
    @Override
    public void exportClassReport(Long classId, String semester, HttpServletResponse response) throws IOException {
        PassRateReportDTO report = generatePassRateReport(classId, semester);
        List<PhysicalTestDTO> details = getByClassAndSemester(classId, semester);
        
        Workbook workbook = new XSSFWorkbook();
        
        Sheet summarySheet = workbook.createSheet("合格率汇总");
        createSummarySheet(summarySheet, report);
        
        Sheet detailSheet = workbook.createSheet("详细成绩");
        createDetailSheet(detailSheet, details);
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + 
            URLEncoder.encode(report.getClassName() + "_体测报告_" + semester + ".xlsx", "UTF-8"));
        
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    private void createSummarySheet(Sheet sheet, PassRateReportDTO report) {
        Row row0 = sheet.createRow(0);
        row0.createCell(0).setCellValue("班级");
        row0.createCell(1).setCellValue(report.getClassName());
        
        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("学期");
        row1.createCell(1).setCellValue(report.getSemester());
        
        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("总人数");
        row2.createCell(1).setCellValue(report.getTotalStudents());
        
        Row row3 = sheet.createRow(3);
        row3.createCell(0).setCellValue("合格人数");
        row3.createCell(1).setCellValue(report.getPassedStudents());
        
        Row row4 = sheet.createRow(4);
        row4.createCell(0).setCellValue("不合格人数");
        row4.createCell(1).setCellValue(report.getFailedStudents());
        
        Row row5 = sheet.createRow(5);
        row5.createCell(0).setCellValue("合格率");
        row5.createCell(1).setCellValue(String.format("%.2f%%", report.getPassRate()));
        
        Row row6 = sheet.createRow(6);
        row6.createCell(0).setCellValue("平均分");
        row6.createCell(1).setCellValue(String.format("%.2f", report.getAverageScore()));
        
        Row row8 = sheet.createRow(8);
        row8.createCell(0).setCellValue("等级分布");
        
        int rowNum = 9;
        for (String grade : new String[]{"A", "B", "C", "D"}) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(grade);
            row.createCell(1).setCellValue(report.getGradeDistribution().getOrDefault(grade, 0));
        }
    }
    
    private void createDetailSheet(Sheet sheet, List<PhysicalTestDTO> details) {
        String[] headers = {"学号", "姓名", "班级", "身高(cm)", "体重(kg)", "BMI", "肺活量", "50米跑(秒)", 
            "坐位体前屈(cm)", "立定跳远(m)", "800/1000米跑", "仰卧起坐/引体向上", "总分", "等级", "是否合格"};
        
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        int rowNum = 1;
        for (PhysicalTestDTO dto : details) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(dto.getStudentNo());
            row.createCell(1).setCellValue(dto.getStudentName());
            row.createCell(2).setCellValue(dto.getClassName());
            row.createCell(3).setCellValue(dto.getHeight() != null ? dto.getHeight() : 0);
            row.createCell(4).setCellValue(dto.getWeight() != null ? dto.getWeight() : 0);
            row.createCell(5).setCellValue(dto.getBmi() != null ? dto.getBmi() : 0);
            row.createCell(6).setCellValue(dto.getVitalCapacity() != null ? dto.getVitalCapacity() : 0);
            row.createCell(7).setCellValue(dto.getRun50m() != null ? dto.getRun50m() : 0);
            row.createCell(8).setCellValue(dto.getSitAndReach() != null ? dto.getSitAndReach() : 0);
            row.createCell(9).setCellValue(dto.getStandingLongJump() != null ? dto.getStandingLongJump() : 0);
            row.createCell(10).setCellValue(dto.getRun800m() != null ? dto.getRun800m() : dto.getRun1000m());
            row.createCell(11).setCellValue(dto.getSitUps() != null ? dto.getSitUps() : 
                (dto.getPullUps() != null ? dto.getPullUps() : 0));
            row.createCell(12).setCellValue(dto.getTotalScore() != null ? dto.getTotalScore() : 0);
            row.createCell(13).setCellValue(dto.getGrade());
            row.createCell(14).setCellValue(dto.getIsPassed() != null && dto.getIsPassed() ? "是" : "否");
        }
    }
    
    @Override
    public PhysicalTestDTO calculateGrade(PhysicalTestDTO dto) {
        PhysicalTest test = new PhysicalTest();
        BeanUtils.copyProperties(dto, test);
        test = calculateScoreAndGrade(test);
        PhysicalTestDTO result = new PhysicalTestDTO();
        BeanUtils.copyProperties(test, result);
        return result;
    }
}
