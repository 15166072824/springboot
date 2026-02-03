package dangod.springboot.module.sports.service;

import dangod.springboot.module.sports.dto.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;

public interface ExerciseService {
    
    ExerciseRecordDTO recordExercise(ExerciseRecordDTO dto);
    
    List<ExerciseRecordDTO> getStudentExerciseHistory(Long studentId, Date startDate, Date endDate);
    
    List<DailyRankDTO> getDailyRanking(Date date);
    
    List<ClassRankDTO> getClassRanking(Long classId, Date startDate, Date endDate);
    
    List<StudentDTO> getStudentsWithoutExercise(Long classId, Date date);
    
    void sendExerciseReminder(Long classId, Date date);
    
    void exportDailyReport(Date date, HttpServletResponse response) throws IOException;
    
    void exportClassDailyReport(Long classId, Date date, HttpServletResponse response) throws IOException;
    
    DailyStatisticsDTO getDailyStatistics(Date date);
    
    boolean hasExercisedToday(Long studentId);
}
