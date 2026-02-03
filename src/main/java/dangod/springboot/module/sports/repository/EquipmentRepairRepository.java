package dangod.springboot.module.sports.repository;

import dangod.springboot.module.sports.entity.EquipmentRepair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface EquipmentRepairRepository extends JpaRepository<EquipmentRepair, Long>, JpaSpecificationExecutor<EquipmentRepair> {
    
    List<EquipmentRepair> findByEquipmentId(Long equipmentId);
    
    List<EquipmentRepair> findByStatus(String status);
    
    List<EquipmentRepair> findByReporterId(Long reporterId);
    
    @Query("SELECT er FROM EquipmentRepair er WHERE er.status IN ('待处理', '处理中')")
    List<EquipmentRepair> findPendingRepairs();
    
    @Query("SELECT er FROM EquipmentRepair er WHERE er.damageDate BETWEEN :startDate AND :endDate")
    List<EquipmentRepair> findByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    @Query("SELECT er.equipmentId, COUNT(er) as repairCount, SUM(er.repairCost) as totalCost " +
           "FROM EquipmentRepair er WHERE er.damageDate BETWEEN :startDate AND :endDate AND er.status = '已完成' " +
           "GROUP BY er.equipmentId ORDER BY repairCount DESC")
    List<Object[]> findRepairStatistics(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    @Query("SELECT SUM(er.repairCost) FROM EquipmentRepair er WHERE er.damageDate BETWEEN :startDate AND :endDate AND er.status = '已完成'")
    Double sumRepairCostByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    @Query("SELECT COUNT(er) FROM EquipmentRepair er WHERE er.damageDate BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    @Query("SELECT COUNT(er) FROM EquipmentRepair er WHERE er.status = :status AND er.damageDate BETWEEN :startDate AND :endDate")
    long countByStatusAndDateRange(@Param("status") String status, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
}
