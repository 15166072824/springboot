package dangod.springboot.module.sports.service;

import dangod.springboot.module.sports.dto.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface PhysicalTestService {
    
    ImportResultDTO importFromExcel(MultipartFile file, String semester);
    
    PhysicalTestDTO savePhysicalTest(PhysicalTestDTO dto);
    
    PhysicalTestDTO getByStudentAndSemester(Long studentId, String semester);
    
    List<PhysicalTestDTO> getByStudentId(Long studentId);
    
    List<PhysicalTestDTO> getByClassAndSemester(Long classId, String semester);
    
    PassRateReportDTO generatePassRateReport(Long classId, String semester);
    
    List<PassRateReportDTO> generateGradePassRateReport(String grade, String semester);
    
    void markWeakStudents(String semester);
    
    List<WeakStudentDTO> getWeakStudents(String semester);
    
    void exportClassReport(Long classId, String semester, HttpServletResponse response) throws IOException;
    
    PhysicalTestDTO calculateGrade(PhysicalTestDTO dto);
}
