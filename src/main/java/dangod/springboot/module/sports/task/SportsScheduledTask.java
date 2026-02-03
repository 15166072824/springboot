package dangod.springboot.module.sports.task;

import dangod.springboot.module.sports.service.EquipmentService;
import dangod.springboot.module.sports.service.ExerciseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class SportsScheduledTask {

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private ExerciseService exerciseService;

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkOverdueBorrows() {
        System.out.println("执行逾期借用检查任务: " + new Date());
        equipmentService.checkOverdueBorrows();
    }

    @Scheduled(cron = "0 0 10 * * ?")
    public void sendOverdueReminder() {
        System.out.println("执行逾期提醒发送任务: " + new Date());
        equipmentService.sendOverdueReminder();
    }

    @Scheduled(cron = "0 0 18 * * ?")
    public void sendExerciseReminder() {
        System.out.println("执行运动提醒任务: " + new Date());
    }

    @Scheduled(cron = "0 0 8 * * ?")
    public void checkLowStockEquipment() {
        System.out.println("执行库存预警检查任务: " + new Date());
    }
}
