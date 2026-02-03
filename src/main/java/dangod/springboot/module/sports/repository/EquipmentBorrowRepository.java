package dangod.springboot.module.sports.repository;

import dangod.springboot.module.sports.entity.EquipmentBorrow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface EquipmentBorrowRepository extends JpaRepository<EquipmentBorrow, Long>, JpaSpecificationExecutor<EquipmentBorrow> {
    
    List<EquipmentBorrow> findByStudentId(Long studentId);
    
    List<EquipmentBorrow> findByEquipmentId(Long equipmentId);
    
    List<EquipmentBorrow> findByStatus(String status);
    
    @Query("SELECT eb FROM EquipmentBorrow eb WHERE eb.status = '借出中' AND eb.expectedReturnDate < :currentDate")
    List<EquipmentBorrow> findOverdueBorrows(@Param("currentDate") Date currentDate);
    
    @Query("SELECT eb FROM EquipmentBorrow eb WHERE eb.studentId = :studentId AND eb.status = '借出中'")
    List<EquipmentBorrow> findActiveBorrowsByStudent(@Param("studentId") Long studentId);
    
    @Modifying
    @Query("UPDATE EquipmentBorrow eb SET eb.status = '已逾期', eb.isOverdue = true, " +
           "eb.overdueDays = DATEDIFF(:currentDate, eb.expectedReturnDate) " +
           "WHERE eb.status = '借出中' AND eb.expectedReturnDate < :currentDate")
    int markOverdueBorrows(@Param("currentDate") Date currentDate);
    
    @Query("SELECT COUNT(eb) FROM EquipmentBorrow eb WHERE eb.equipmentId = :equipmentId AND eb.status = '借出中'")
    long countActiveBorrowsByEquipment(@Param("equipmentId") Long equipmentId);
    
    @Query("SELECT eb.equipmentId, COUNT(eb) as borrowCount FROM EquipmentBorrow eb " +
           "WHERE eb.borrowDate BETWEEN :startDate AND :endDate " +
           "GROUP BY eb.equipmentId ORDER BY borrowCount DESC")
    List<Object[]> findMostBorrowedEquipment(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    @Query("SELECT SUM(eb.quantity) FROM EquipmentBorrow eb WHERE eb.equipmentId = :equipmentId AND eb.status = '已归还'")
    Long sumReturnedQuantityByEquipment(@Param("equipmentId") Long equipmentId);
    
    @Query("SELECT COUNT(eb) FROM EquipmentBorrow eb WHERE eb.borrowDate BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
}
