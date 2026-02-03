package dangod.springboot.repository;

import dangod.springboot.entity.Clazz;
import dangod.springboot.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByStudentNoAndIsDeletedFalse(String studentNo);
    
    List<Student> findByClazzAndIsDeletedFalse(Clazz clazz);
    
    List<Student> findByIsWeakTrueAndIsDeletedTrue();
    
    List<Student> findByIsWeakTrueAndIsDeletedFalse();
}
