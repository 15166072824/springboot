package dangod.springboot.module.sports.repository;

import dangod.springboot.module.sports.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    
    Optional<Student> findByStudentNo(String studentNo);
    
    List<Student> findByClassId(Long classId);
    
    List<Student> findByClassName(String className);
    
    List<Student> findByGrade(String grade);
    
    List<Student> findByIsWeak(Boolean isWeak);
    
    @Modifying
    @Query("UPDATE Student s SET s.isWeak = :isWeak, s.weakReason = :reason WHERE s.id = :id")
    int updateWeakStatus(@Param("id") Long id, @Param("isWeak") Boolean isWeak, @Param("reason") String reason);
    
    @Query("SELECT s FROM Student s WHERE s.classId = :classId AND s.id NOT IN (SELECT p.studentId FROM PhysicalTest p WHERE p.semester = :semester)")
    List<Student> findStudentsWithoutTest(@Param("classId") Long classId, @Param("semester") String semester);
    
    long countByClassId(Long classId);
    
    long countByIsWeak(Boolean isWeak);
}
