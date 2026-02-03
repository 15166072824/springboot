package dangod.springboot.repository;

import dangod.springboot.entity.Equipment;
import dangod.springboot.entity.EquipmentBorrow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EquipmentBorrowRepository extends JpaRepository<EquipmentBorrow, Integer>, JpaSpecificationExecutor<EquipmentBorrow> {
    
    List<EquipmentBorrow> findByEquipment(Equipment equipment);
    
    List<EquipmentBorrow> findByBorrowerIdAndBorrowerType(Integer borrowerId, String borrowerType);
    
    List<EquipmentBorrow> findByStatus(String status);
    
    @Query("SELECT b FROM EquipmentBorrow b WHERE b.status = '已借出' AND b.expectedReturnDate < :today")
    List<EquipmentBorrow> findOverdueBorrows(@Param("today") LocalDate today);
    
    @Query("SELECT b FROM EquipmentBorrow b WHERE b.status = '已借出' AND b.expectedReturnDate BETWEEN :today AND :threeDaysLater")
    List<EquipmentBorrow> findBorrowsDueSoon(@Param("today") LocalDate today, @Param("threeDaysLater") LocalDate threeDaysLater);
    
    @Query("SELECT COUNT(b) FROM EquipmentBorrow b WHERE b.status = '已借出' AND b.equipment.id = :equipmentId")
    Long countBorrowedByEquipmentId(@Param("equipmentId") Integer equipmentId);
    
    @Query("SELECT b.equipment.id, COUNT(b) as borrowCount FROM EquipmentBorrow b " +
           "WHERE b.borrowDate BETWEEN :startDate AND :endDate " +
           "GROUP BY b.equipment.id ORDER BY borrowCount DESC")
    List<Object[]> findEquipmentUsageRanking(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT b FROM EquipmentBorrow b WHERE b.borrowDate BETWEEN :startDate AND :endDate")
    List<EquipmentBorrow> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
