package dangod.springboot.repository;

import dangod.springboot.entity.Equipment;
import dangod.springboot.entity.EquipmentRepair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepairRepository extends JpaRepository<EquipmentRepair, Integer>, JpaSpecificationExecutor<EquipmentRepair> {
    
    List<EquipmentRepair> findByEquipment(Equipment equipment);
    
    List<EquipmentRepair> findByStatus(String status);
    
    List<EquipmentRepair> findByEquipmentAndStatus(Equipment equipment, String status);
}
