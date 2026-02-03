package dangod.springboot.repository;

import dangod.springboot.entity.RunningRecord;
import dangod.springboot.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RunningRecordRepository extends JpaRepository<RunningRecord, Integer>, JpaSpecificationExecutor<RunningRecord> {
    
    List<RunningRecord> findByRecordDate(LocalDate recordDate);
    
    List<RunningRecord> findByStudentAndRecordDate(Student student, LocalDate recordDate);
    
    Optional<RunningRecord> findByStudentIdAndRecordDate(Integer studentId, LocalDate recordDate);
    
    List<RunningRecord> findByRecordDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT r FROM RunningRecord r WHERE r.student.clazz.id = :classId AND r.recordDate = :recordDate")
    List<RunningRecord> findByClassIdAndRecordDate(@Param("classId") Integer classId, @Param("recordDate") LocalDate recordDate);
    
    @Query("SELECT r FROM RunningRecord r WHERE r.student.clazz.id = :classId AND r.recordDate BETWEEN :startDate AND :endDate")
    List<RunningRecord> findByClassIdAndDateRange(@Param("classId") Integer classId, 
                                                  @Param("startDate") LocalDate startDate, 
                                                  @Param("endDate") LocalDate endDate);
    
    @Query("SELECT r.student.id, SUM(r.distance) as totalDistance FROM RunningRecord r " +
           "WHERE r.recordDate BETWEEN :startDate AND :endDate " +
           "GROUP BY r.student.id ORDER BY totalDistance DESC")
    List<Object[]> findStudentDistanceRanking(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT r.student.clazz.id, SUM(r.distance) as totalDistance FROM RunningRecord r " +
           "WHERE r.recordDate BETWEEN :startDate AND :endDate " +
           "GROUP BY r.student.clazz.id ORDER BY totalDistance DESC")
    List<Object[]> findClassDistanceRanking(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(DISTINCT r.student.id) FROM RunningRecord r WHERE r.recordDate = :recordDate")
    Long countStudentsExercisedOnDate(@Param("recordDate") LocalDate recordDate);
    
    @Query("SELECT r.student.id FROM RunningRecord r WHERE r.recordDate = :recordDate")
    List<Integer> findStudentIdsExercisedOnDate(@Param("recordDate") LocalDate recordDate);
}
