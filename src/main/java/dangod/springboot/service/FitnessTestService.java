package dangod.springboot.service;

import dangod.springboot.common.BusinessException;
import dangod.springboot.common.ExcelUtil;
import dangod.springboot.entity.Clazz;
import dangod.springboot.entity.FitnessTest;
import dangod.springboot.entity.Student;
import dangod.springboot.repository.ClazzRepository;
import dangod.springboot.repository.FitnessTestRepository;
import dangod.springboot.repository.StudentRepository;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class FitnessTestService {

    @Autowired
    private FitnessTestRepository fitnessTestRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClazzRepository clazzRepository;

    public void importFitnessTest(MultipartFile file, String testYear) throws IOException {
        Workbook workbook = ExcelUtil.readWorkbook(file);
        Sheet sheet = workbook.getSheetAt(0);
        List<List<String>> data = ExcelUtil.readSheet(sheet, 1);

        for (List<String> row : data) {
            if (row.size() < 3) continue;

            String studentNo = row.get(0);
            Optional<Student> studentOpt = studentRepository.findByStudentNoAndIsDeletedFalse(studentNo);
            if (!studentOpt.isPresent()) {
                continue;
            }
            Student student = studentOpt.get();

            FitnessTest test = fitnessTestRepository.findByStudentAndTestYear(student, testYear)
                    .orElse(new FitnessTest());
            test.setStudent(student);
            test.setTestYear(testYear);
            test.setTestDate(LocalDate.now());

            try {
                if (row.size() > 3 && !row.get(3).isEmpty()) {
                    test.setHeight(new BigDecimal(row.get(3)));
                }
                if (row.size() > 4 && !row.get(4).isEmpty()) {
                    test.setWeight(new BigDecimal(row.get(4)));
                }
                if (row.size() > 5 && !row.get(5).isEmpty()) {
                    test.setVitalCapacity(Integer.parseInt(row.get(5)));
                }
                if (row.size() > 6 && !row.get(6).isEmpty()) {
                    test.setFiftyMeter(new BigDecimal(row.get(6)));
                }
                if (row.size() > 7 && !row.get(7).isEmpty()) {
                    test.setSitAndReach(new BigDecimal(row.get(7)));
                }
                if (row.size() > 8 && !row.get(8).isEmpty()) {
                    if ("男".equals(student.getGender())) {
                        test.setOneThousandMeter(new BigDecimal(row.get(8)));
                    } else {
                        test.setEightHundredMeter(new BigDecimal(row.get(8)));
                    }
                }
                if (row.size() > 9 && !row.get(9).isEmpty()) {
                    if ("男".equals(student.getGender())) {
                        test.setPullUp(Integer.parseInt(row.get(9)));
                    } else {
                        test.setSitUps(Integer.parseInt(row.get(9)));
                    }
                }
                if (row.size() > 10 && !row.get(10).isEmpty()) {
                    test.setLongJump(new BigDecimal(row.get(10)));
                }
            } catch (Exception e) {
            }

            calculateScore(test);
            fitnessTestRepository.save(test);
        }
        workbook.close();
    }

    private void calculateScore(FitnessTest test) {
        BigDecimal totalScore = BigDecimal.ZERO;
        int count = 0;

        if (test.getVitalCapacity() != null) {
            totalScore = totalScore.add(calculateVitalCapacityScore(test));
            count++;
        }
        if (test.getFiftyMeter() != null) {
            totalScore = totalScore.add(calculateFiftyMeterScore(test));
            count++;
        }
        if (test.getSitAndReach() != null) {
            totalScore = totalScore.add(calculateSitAndReachScore(test));
            count++;
        }
        if ("男".equals(test.getStudent().getGender())) {
            if (test.getOneThousandMeter() != null) {
                totalScore = totalScore.add(calculateOneThousandMeterScore(test));
                count++;
            }
            if (test.getPullUp() != null) {
                totalScore = totalScore.add(calculatePullUpScore(test));
                count++;
            }
        } else {
            if (test.getEightHundredMeter() != null) {
                totalScore = totalScore.add(calculateEightHundredMeterScore(test));
                count++;
            }
            if (test.getSitUps() != null) {
                totalScore = totalScore.add(calculateSitUpsScore(test));
                count++;
            }
        }
        if (test.getLongJump() != null) {
            totalScore = totalScore.add(calculateLongJumpScore(test));
            count++;
        }

        if (count > 0) {
            test.setTotalScore(totalScore.divide(BigDecimal.valueOf(count), 1, BigDecimal.ROUND_HALF_UP));
        }

        if (test.getTotalScore() != null) {
            if (test.getTotalScore().compareTo(BigDecimal.valueOf(85)) >= 0) {
                test.setGrade("A");
                test.setIsPass(true);
            } else if (test.getTotalScore().compareTo(BigDecimal.valueOf(70)) >= 0) {
                test.setGrade("B");
                test.setIsPass(true);
            } else if (test.getTotalScore().compareTo(BigDecimal.valueOf(60)) >= 0) {
                test.setGrade("C");
                test.setIsPass(true);
            } else {
                test.setGrade("D");
                test.setIsPass(false);
            }
        }
    }

    private BigDecimal calculateVitalCapacityScore(FitnessTest test) {
        Integer vc = test.getVitalCapacity();
        if ("男".equals(test.getStudent().getGender())) {
            if (vc >= 4800) return BigDecimal.valueOf(100);
            if (vc >= 4000) return BigDecimal.valueOf(85);
            if (vc >= 3500) return BigDecimal.valueOf(70);
            if (vc >= 3000) return BigDecimal.valueOf(60);
            return BigDecimal.valueOf(40);
        } else {
            if (vc >= 3600) return BigDecimal.valueOf(100);
            if (vc >= 3000) return BigDecimal.valueOf(85);
            if (vc >= 2500) return BigDecimal.valueOf(70);
            if (vc >= 2000) return BigDecimal.valueOf(60);
            return BigDecimal.valueOf(40);
        }
    }

    private BigDecimal calculateFiftyMeterScore(FitnessTest test) {
        BigDecimal time = test.getFiftyMeter();
        if ("男".equals(test.getStudent().getGender())) {
            if (time.compareTo(BigDecimal.valueOf(7.5)) <= 0) return BigDecimal.valueOf(100);
            if (time.compareTo(BigDecimal.valueOf(8.5)) <= 0) return BigDecimal.valueOf(85);
            if (time.compareTo(BigDecimal.valueOf(9.3)) <= 0) return BigDecimal.valueOf(70);
            if (time.compareTo(BigDecimal.valueOf(10.0)) <= 0) return BigDecimal.valueOf(60);
            return BigDecimal.valueOf(40);
        } else {
            if (time.compareTo(BigDecimal.valueOf(8.0)) <= 0) return BigDecimal.valueOf(100);
            if (time.compareTo(BigDecimal.valueOf(9.0)) <= 0) return BigDecimal.valueOf(85);
            if (time.compareTo(BigDecimal.valueOf(9.8)) <= 0) return BigDecimal.valueOf(70);
            if (time.compareTo(BigDecimal.valueOf(10.5)) <= 0) return BigDecimal.valueOf(60);
            return BigDecimal.valueOf(40);
        }
    }

    private BigDecimal calculateSitAndReachScore(FitnessTest test) {
        BigDecimal value = test.getSitAndReach();
        if ("男".equals(test.getStudent().getGender())) {
            if (value.compareTo(BigDecimal.valueOf(22)) >= 0) return BigDecimal.valueOf(100);
            if (value.compareTo(BigDecimal.valueOf(18)) >= 0) return BigDecimal.valueOf(85);
            if (value.compareTo(BigDecimal.valueOf(12)) >= 0) return BigDecimal.valueOf(70);
            if (value.compareTo(BigDecimal.valueOf(5)) >= 0) return BigDecimal.valueOf(60);
            return BigDecimal.valueOf(40);
        } else {
            if (value.compareTo(BigDecimal.valueOf(23)) >= 0) return BigDecimal.valueOf(100);
            if (value.compareTo(BigDecimal.valueOf(20)) >= 0) return BigDecimal.valueOf(85);
            if (value.compareTo(BigDecimal.valueOf(15)) >= 0) return BigDecimal.valueOf(70);
            if (value.compareTo(BigDecimal.valueOf(10)) >= 0) return BigDecimal.valueOf(60);
            return BigDecimal.valueOf(40);
        }
    }

    private BigDecimal calculateOneThousandMeterScore(FitnessTest test) {
        BigDecimal time = test.getOneThousandMeter();
        if (time.compareTo(BigDecimal.valueOf(240)) <= 0) return BigDecimal.valueOf(100);
        if (time.compareTo(BigDecimal.valueOf(280)) <= 0) return BigDecimal.valueOf(85);
        if (time.compareTo(BigDecimal.valueOf(320)) <= 0) return BigDecimal.valueOf(70);
        if (time.compareTo(BigDecimal.valueOf(360)) <= 0) return BigDecimal.valueOf(60);
        return BigDecimal.valueOf(40);
    }

    private BigDecimal calculateEightHundredMeterScore(FitnessTest test) {
        BigDecimal time = test.getEightHundredMeter();
        if (time.compareTo(BigDecimal.valueOf(200)) <= 0) return BigDecimal.valueOf(100);
        if (time.compareTo(BigDecimal.valueOf(240)) <= 0) return BigDecimal.valueOf(85);
        if (time.compareTo(BigDecimal.valueOf(280)) <= 0) return BigDecimal.valueOf(70);
        if (time.compareTo(BigDecimal.valueOf(320)) <= 0) return BigDecimal.valueOf(60);
        return BigDecimal.valueOf(40);
    }

    private BigDecimal calculatePullUpScore(FitnessTest test) {
        Integer count = test.getPullUp();
        if (count >= 19) return BigDecimal.valueOf(100);
        if (count >= 15) return BigDecimal.valueOf(85);
        if (count >= 10) return BigDecimal.valueOf(70);
        if (count >= 6) return BigDecimal.valueOf(60);
        return BigDecimal.valueOf(40);
    }

    private BigDecimal calculateSitUpsScore(FitnessTest test) {
        Integer count = test.getSitUps();
        if (count >= 52) return BigDecimal.valueOf(100);
        if (count >= 45) return BigDecimal.valueOf(85);
        if (count >= 36) return BigDecimal.valueOf(70);
        if (count >= 26) return BigDecimal.valueOf(60);
        return BigDecimal.valueOf(40);
    }

    private BigDecimal calculateLongJumpScore(FitnessTest test) {
        BigDecimal value = test.getLongJump();
        if ("男".equals(test.getStudent().getGender())) {
            if (value.compareTo(BigDecimal.valueOf(250)) >= 0) return BigDecimal.valueOf(100);
            if (value.compareTo(BigDecimal.valueOf(225)) >= 0) return BigDecimal.valueOf(85);
            if (value.compareTo(BigDecimal.valueOf(200)) >= 0) return BigDecimal.valueOf(70);
            if (value.compareTo(BigDecimal.valueOf(175)) >= 0) return BigDecimal.valueOf(60);
            return BigDecimal.valueOf(40);
        } else {
            if (value.compareTo(BigDecimal.valueOf(200)) >= 0) return BigDecimal.valueOf(100);
            if (value.compareTo(BigDecimal.valueOf(180)) >= 0) return BigDecimal.valueOf(85);
            if (value.compareTo(BigDecimal.valueOf(160)) >= 0) return BigDecimal.valueOf(70);
            if (value.compareTo(BigDecimal.valueOf(140)) >= 0) return BigDecimal.valueOf(60);
            return BigDecimal.valueOf(40);
        }
    }

    public List<FitnessTest> getWeakStudents(String testYear) {
        return fitnessTestRepository.findWeakStudentsByTestYear(testYear, 60.0);
    }

    public Map<String, Object> getClassPassRate(Integer classId, String testYear) {
        Long total = fitnessTestRepository.countTotalByClassIdAndTestYear(classId, testYear);
        Long passCount = fitnessTestRepository.countPassByClassIdAndTestYear(classId, testYear);
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("passCount", passCount);
        result.put("passRate", total > 0 ? String.format("%.2f%%", passCount * 100.0 / total) : "0%");
        return result;
    }

    public void exportClassReport(Integer classId, String testYear, HttpServletResponse response) throws IOException {
        List<FitnessTest> tests = fitnessTestRepository.findByClassIdAndTestYear(classId, testYear);
        String[] headers = {"学号", "姓名", "性别", "身高", "体重", "肺活量", "50米", "坐位体前屈", "耐力跑", "力量项目", "立定跳远", "总分", "等级", "是否合格"};
        List<List<String>> data = new ArrayList<>();
        for (FitnessTest test : tests) {
            List<String> row = new ArrayList<>();
            row.add(test.getStudent().getStudentNo());
            row.add(test.getStudent().getName());
            row.add(test.getStudent().getGender());
            row.add(test.getHeight() != null ? test.getHeight().toString() : "");
            row.add(test.getWeight() != null ? test.getWeight().toString() : "");
            row.add(test.getVitalCapacity() != null ? test.getVitalCapacity().toString() : "");
            row.add(test.getFiftyMeter() != null ? test.getFiftyMeter().toString() : "");
            row.add(test.getSitAndReach() != null ? test.getSitAndReach().toString() : "");
            if ("男".equals(test.getStudent().getGender())) {
                row.add(test.getOneThousandMeter() != null ? test.getOneThousandMeter().toString() : "");
                row.add(test.getPullUp() != null ? test.getPullUp().toString() : "");
            } else {
                row.add(test.getEightHundredMeter() != null ? test.getEightHundredMeter().toString() : "");
                row.add(test.getSitUps() != null ? test.getSitUps().toString() : "");
            }
            row.add(test.getLongJump() != null ? test.getLongJump().toString() : "");
            row.add(test.getTotalScore() != null ? test.getTotalScore().toString() : "");
            row.add(test.getGrade() != null ? test.getGrade() : "");
            row.add(test.getIsPass() != null && test.getIsPass() ? "合格" : "不合格");
            data.add(row);
        }
        ExcelUtil.exportExcel(response, "班级体测报告_" + testYear, headers, data);
    }

    public void markWeakStudents(String testYear) {
        List<FitnessTest> weakTests = fitnessTestRepository.findWeakStudentsByTestYear(testYear, 60.0);
        for (FitnessTest test : weakTests) {
            Student student = test.getStudent();
            if (!student.getIsWeak()) {
                student.setIsWeak(true);
                student.setWeakReason("体测成绩不合格");
                studentRepository.save(student);
            }
        }
    }
}
