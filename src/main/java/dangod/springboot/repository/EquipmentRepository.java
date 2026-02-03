package dangod.springboot.repository;

import dangod.springboot.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Integer>, JpaSpecificationExecutor<Equipment> {
    
    Optional<Equipment> findByEquipmentNo(String equipmentNo);
    
    List<Equipment> findByStatus(String status);
    
    List<Equipment> findByCategory(String category);
    
    @Query("SELECT e FROM Equipment e WHERE e.availableQuantity < e.minStock")
    List<Equipment> findLowStockEquipment();
    
    @Query("SELECT e FROM Equipment e WHERE e.availableQuantity = 0")
    List<Equipment> findOutOfStockEquipment();
    
    @Query("SELECT e FROM Equipment e WHERE e.status = :status")
    List<Equipment> findByStatusOrderByEquipmentNo(@Param("status") String status);
    
    @Query("SELECT COUNT(e) FROM Equipment e WHERE e.availableQuantity < e.minStock")
    Long countLowStockEquipment();
}
