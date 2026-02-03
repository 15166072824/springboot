package dangod.springboot.module.sports.repository;

import dangod.springboot.module.sports.entity.ExerciseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ExerciseRecordRepository extends JpaRepository<ExerciseRecord, Long>, JpaSpecificationExecutor<ExerciseRecord> {
    
    List<ExerciseRecord> findByStudentId(Long studentId);
    
    List<ExerciseRecord> findByStudentIdAndExerciseDate(Long studentId, Date exerciseDate);
    
    @Query("SELECT er FROM ExerciseRecord er WHERE er.studentId = :studentId AND er.exerciseDate BETWEEN :startDate AND :endDate")
    List<ExerciseRecord> findByStudentIdAndDateRange(@Param("studentId") Long studentId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    @Query("SELECT er FROM ExerciseRecord er WHERE er.exerciseDate = :date AND er.studentId IN (SELECT s.id FROM Student s WHERE s.classId = :classId)")
    List<ExerciseRecord> findByClassIdAndDate(@Param("classId") Long classId, @Param("date") Date date);
    
    @Query("SELECT er.studentId, SUM(er.distance) as totalDistance, SUM(er.duration) as totalDuration, COUNT(er) as exerciseCount " +
           "FROM ExerciseRecord er WHERE er.exerciseDate = :date AND er.isValid = true " +
           "GROUP BY er.studentId ORDER BY totalDistance DESC")
    List<Object[]> findDailyRanking(@Param("date") Date date);
    
    @Query("SELECT er.studentId, SUM(er.distance) as totalDistance, SUM(er.duration) as totalDuration, COUNT(er) as exerciseCount " +
           "FROM ExerciseRecord er WHERE er.exerciseDate BETWEEN :startDate AND :endDate AND er.isValid = true " +
           "AND er.studentId IN (SELECT s.id FROM Student s WHERE s.classId = :classId) " +
           "GROUP BY er.studentId ORDER BY totalDistance DESC")
    List<Object[]> findClassRankingByDateRange(@Param("classId") Long classId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    @Query("SELECT s.id FROM Student s WHERE s.classId = :classId AND s.id NOT IN " +
           "(SELECT er.studentId FROM ExerciseRecord er WHERE er.exerciseDate = :date AND er.isValid = true)")
    List<Long> findStudentsWithoutExercise(@Param("classId") Long classId, @Param("date") Date date);
    
    @Query("SELECT COUNT(DISTINCT er.studentId) FROM ExerciseRecord er WHERE er.exerciseDate = :date AND er.isValid = true")
    long countActiveStudents(@Param("date") Date date);
    
    @Query("SELECT SUM(er.distance) FROM ExerciseRecord er WHERE er.exerciseDate = :date AND er.isValid = true")
    Double sumTotalDistance(@Param("date") Date date);
    
    @Query("SELECT SUM(er.duration) FROM ExerciseRecord er WHERE er.exerciseDate = :date AND er.isValid = true")
    Integer sumTotalDuration(@Param("date") Date date);
    
    @Query("SELECT AVG(er.distance) FROM ExerciseRecord er WHERE er.exerciseDate = :date AND er.isValid = true")
    Double calculateAverageDistance(@Param("date") Date date);
    
    boolean existsByStudentIdAndExerciseDateAndIsValid(Long studentId, Date exerciseDate, Boolean isValid);
}
