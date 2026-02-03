package dangod.springboot.repository;

import dangod.springboot.entity.FitnessTest;
import dangod.springboot.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FitnessTestRepository extends JpaRepository<FitnessTest, Integer>, JpaSpecificationExecutor<FitnessTest> {
    Optional<FitnessTest> findByStudentAndTestYear(Student student, String testYear);
    
    List<FitnessTest> findByTestYear(String testYear);
    
    @Query("SELECT f FROM FitnessTest f WHERE f.student.clazz.id = :classId AND f.testYear = :testYear")
    List<FitnessTest> findByClassIdAndTestYear(@Param("classId") Integer classId, @Param("testYear") String testYear);
    
    @Query("SELECT COUNT(f) FROM FitnessTest f WHERE f.student.clazz.id = :classId AND f.testYear = :testYear AND f.isPass = true")
    Long countPassByClassIdAndTestYear(@Param("classId") Integer classId, @Param("testYear") String testYear);
    
    @Query("SELECT COUNT(f) FROM FitnessTest f WHERE f.student.clazz.id = :classId AND f.testYear = :testYear")
    Long countTotalByClassIdAndTestYear(@Param("classId") Integer classId, @Param("testYear") String testYear);
    
    @Query("SELECT f FROM FitnessTest f WHERE f.totalScore < :score AND f.testYear = :testYear")
    List<FitnessTest> findWeakStudentsByTestYear(@Param("testYear") String testYear, @Param("score") Double score);
    
    List<FitnessTest> findByStudentAndIsPassFalse(Student student);
}
