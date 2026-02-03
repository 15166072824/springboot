package dangod.springboot.controller;

import dangod.springboot.common.Result;
import dangod.springboot.entity.FitnessTest;
import dangod.springboot.service.FitnessTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fitness")
public class FitnessTestController {

    @Autowired
    private FitnessTestService fitnessTestService;

    @PostMapping("/import")
    public Result<?> importFitnessTest(@RequestParam("file") MultipartFile file,
                                       @RequestParam("testYear") String testYear) {
        try {
            fitnessTestService.importFitnessTest(file, testYear);
            return Result.success("导入成功");
        } catch (IOException e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }

    @GetMapping("/weak-students")
    public Result<List<FitnessTest>> getWeakStudents(@RequestParam("testYear") String testYear) {
        List<FitnessTest> weakStudents = fitnessTestService.getWeakStudents(testYear);
        return Result.success(weakStudents);
    }

    @GetMapping("/class-pass-rate")
    public Result<Map<String, Object>> getClassPassRate(@RequestParam("classId") Integer classId,
                                                        @RequestParam("testYear") String testYear) {
        Map<String, Object> result = fitnessTestService.getClassPassRate(classId, testYear);
        return Result.success(result);
    }

    @GetMapping("/export-class-report")
    public void exportClassReport(@RequestParam("classId") Integer classId,
                                  @RequestParam("testYear") String testYear,
                                  HttpServletResponse response) {
        try {
            fitnessTestService.exportClassReport(classId, testYear, response);
        } catch (IOException e) {
            throw new RuntimeException("导出失败: " + e.getMessage());
        }
    }

    @PostMapping("/mark-weak-students")
    public Result<?> markWeakStudents(@RequestParam("testYear") String testYear) {
        fitnessTestService.markWeakStudents(testYear);
        return Result.success("体弱学生标记完成");
    }
}
