package dangod.springboot.module.sports.repository;

import dangod.springboot.module.sports.entity.PhysicalTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PhysicalTestRepository extends JpaRepository<PhysicalTest, Long>, JpaSpecificationExecutor<PhysicalTest> {
    
    Optional<PhysicalTest> findByStudentIdAndSemester(Long studentId, String semester);
    
    List<PhysicalTest> findByStudentId(Long studentId);
    
    List<PhysicalTest> findBySemester(String semester);
    
    @Query("SELECT p FROM PhysicalTest p WHERE p.studentId IN (SELECT s.id FROM Student s WHERE s.classId = :classId) AND p.semester = :semester")
    List<PhysicalTest> findByClassIdAndSemester(@Param("classId") Long classId, @Param("semester") String semester);
    
    @Query("SELECT p FROM PhysicalTest p WHERE p.studentId IN (SELECT s.id FROM Student s WHERE s.grade = :grade) AND p.semester = :semester")
    List<PhysicalTest> findByGradeAndSemester(@Param("grade") String grade, @Param("semester") String semester);
    
    @Query("SELECT COUNT(p) FROM PhysicalTest p WHERE p.studentId IN (SELECT s.id FROM Student s WHERE s.classId = :classId) AND p.semester = :semester AND p.isPassed = true")
    long countPassedByClassIdAndSemester(@Param("classId") Long classId, @Param("semester") String semester);
    
    @Query("SELECT COUNT(p) FROM PhysicalTest p WHERE p.studentId IN (SELECT s.id FROM Student s WHERE s.classId = :classId) AND p.semester = :semester")
    long countByClassIdAndSemester(@Param("classId") Long classId, @Param("semester") String semester);
    
    @Query("SELECT p.grade, COUNT(p) FROM PhysicalTest p WHERE p.studentId IN (SELECT s.id FROM Student s WHERE s.classId = :classId) AND p.semester = :semester GROUP BY p.grade")
    List<Object[]> countGradeDistributionByClassAndSemester(@Param("classId") Long classId, @Param("semester") String semester);
    
    @Query("SELECT AVG(p.totalScore) FROM PhysicalTest p WHERE p.studentId IN (SELECT s.id FROM Student s WHERE s.classId = :classId) AND p.semester = :semester")
    Double calculateAverageScoreByClassAndSemester(@Param("classId") Long classId, @Param("semester") String semester);
    
    List<PhysicalTest> findByTotalScoreLessThanAndSemester(Double score, String semester);
    
    @Query("SELECT p FROM PhysicalTest p WHERE p.bmi < 18.5 OR p.bmi > 28 OR p.totalScore < 60")
    List<PhysicalTest> findWeakStudents();
}
