package dangod.springboot.module.sports.repository;

import dangod.springboot.module.sports.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long>, JpaSpecificationExecutor<Equipment> {
    
    Optional<Equipment> findByCode(String code);
    
    List<Equipment> findByCategory(String category);
    
    List<Equipment> findByStatus(String status);
    
    @Query("SELECT e FROM Equipment e WHERE e.availableQuantity <= e.warningThreshold")
    List<Equipment> findLowStockEquipment();
    
    @Modifying
    @Query("UPDATE Equipment e SET e.availableQuantity = e.availableQuantity - :quantity, " +
           "e.borrowedQuantity = e.borrowedQuantity + :quantity WHERE e.id = :id AND e.availableQuantity >= :quantity")
    int borrowEquipment(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Modifying
    @Query("UPDATE Equipment e SET e.availableQuantity = e.availableQuantity + :quantity, " +
           "e.borrowedQuantity = e.borrowedQuantity - :quantity WHERE e.id = :id")
    int returnEquipment(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Modifying
    @Query("UPDATE Equipment e SET e.availableQuantity = e.availableQuantity - :quantity, " +
           "e.maintenanceQuantity = e.maintenanceQuantity + :quantity WHERE e.id = :id AND e.availableQuantity >= :quantity")
    int sendToMaintenance(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Modifying
    @Query("UPDATE Equipment e SET e.availableQuantity = e.availableQuantity + :quantity, " +
           "e.maintenanceQuantity = e.maintenanceQuantity - :quantity WHERE e.id = :id")
    int completeMaintenance(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Modifying
    @Query("UPDATE Equipment e SET e.availableQuantity = e.availableQuantity - :quantity, " +
           "e.damagedQuantity = e.damagedQuantity + :quantity WHERE e.id = :id AND e.availableQuantity >= :quantity")
    int markAsDamaged(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Query("SELECT COUNT(e) FROM Equipment e WHERE e.status = :status")
    long countByStatus(@Param("status") String status);
    
    @Query("SELECT e.category, COUNT(e) FROM Equipment e GROUP BY e.category")
    List<Object[]> countByCategory();
    
    @Query("SELECT SUM(e.totalQuantity) FROM Equipment e")
    Long sumTotalQuantity();
    
    @Query("SELECT SUM(e.borrowedQuantity) FROM Equipment e")
    Long sumBorrowedQuantity();
}
