package dangod.springboot.repository;

import dangod.springboot.entity.Clazz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClazzRepository extends JpaRepository<Clazz, Integer>, JpaSpecificationExecutor<Clazz> {
    Optional<Clazz> findByClassNameAndGradeAndIsDeletedFalse(String className, String grade);
    
    List<Clazz> findByIsDeletedFalse();
    
    List<Clazz> findByGradeAndIsDeletedFalse(String grade);
}
