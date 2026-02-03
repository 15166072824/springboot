package dangod.springboot.module.sports.service.impl;

import dangod.springboot.module.sports.dto.*;
import dangod.springboot.module.sports.entity.*;
import dangod.springboot.module.sports.enums.BorrowStatus;
import dangod.springboot.module.sports.enums.EquipmentStatus;
import dangod.springboot.module.sports.enums.RepairStatus;
import dangod.springboot.module.sports.repository.*;
import dangod.springboot.module.sports.service.EquipmentService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EquipmentServiceImpl implements EquipmentService {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private EquipmentBorrowRepository equipmentBorrowRepository;

    @Autowired
    private EquipmentRepairRepository equipmentRepairRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    @Transactional
    public EquipmentDTO addEquipment(EquipmentDTO dto) {
        Equipment equipment = new Equipment();
        BeanUtils.copyProperties(dto, equipment);

        if (equipment.getCode() == null || equipment.getCode().isEmpty()) {
            equipment.setCode(generateEquipmentCode());
        }

        equipment.setAvailableQuantity(equipment.getTotalQuantity());
        equipment.setBorrowedQuantity(0);
        equipment.setDamagedQuantity(0);
        equipment.setMaintenanceQuantity(0);
        equipment.setStatus(EquipmentStatus.NORMAL.name());

        Equipment saved = equipmentRepository.save(equipment);
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public EquipmentDTO updateEquipment(Long id, EquipmentDTO dto) {
        Optional<Equipment> optional = equipmentRepository.findById(id);
        if (!optional.isPresent()) {
            throw new RuntimeException("器材不存在");
        }

        Equipment equipment = optional.get();
        BeanUtils.copyProperties(dto, equipment, "id", "code", "availableQuantity", "borrowedQuantity", "damagedQuantity", "maintenanceQuantity", "createTime");

        Equipment saved = equipmentRepository.save(equipment);
        return convertToDTO(saved);
    }

    @Override
    public EquipmentDTO getEquipmentById(Long id) {
        Optional<Equipment> optional = equipmentRepository.findById(id);
        if (!optional.isPresent()) {
            throw new RuntimeException("器材不存在");
        }
        return convertToDTO(optional.get());
    }

    @Override
    public List<EquipmentDTO> getAllEquipment() {
        return equipmentRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<EquipmentDTO> getEquipmentByCategory(String category) {
        return equipmentRepository.findByCategory(category).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<EquipmentDTO> getLowStockEquipment() {
        return equipmentRepository.findLowStockEquipment().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteEquipment(Long id) {
        equipmentRepository.deleteById(id);
    }

    @Override
    @Transactional
    public EquipmentBorrowDTO borrowEquipment(EquipmentBorrowDTO dto) {
        Optional<Equipment> equipmentOpt = equipmentRepository.findById(dto.getEquipmentId());
        if (!equipmentOpt.isPresent()) {
            throw new RuntimeException("器材不存在");
        }

        Equipment equipment = equipmentOpt.get();
        if (equipment.getAvailableQuantity() < dto.getQuantity()) {
            throw new RuntimeException("器材库存不足");
        }

        int updated = equipmentRepository.borrowEquipment(dto.getEquipmentId(), dto.getQuantity());
        if (updated == 0) {
            throw new RuntimeException("借出失败，库存不足");
        }

        EquipmentBorrow borrow = new EquipmentBorrow();
        BeanUtils.copyProperties(dto, borrow);
        borrow.setBorrowDate(new Date());
        borrow.setStatus(BorrowStatus.BORROWED.name());
        borrow.setIsOverdue(false);
        borrow.setOverdueDays(0);

        EquipmentBorrow saved = equipmentBorrowRepository.save(borrow);
        return convertBorrowToDTO(saved);
    }

    @Override
    @Transactional
    public EquipmentBorrowDTO returnEquipment(Long borrowId) {
        Optional<EquipmentBorrow> borrowOpt = equipmentBorrowRepository.findById(borrowId);
        if (!borrowOpt.isPresent()) {
            throw new RuntimeException("借用记录不存在");
        }

        EquipmentBorrow borrow = borrowOpt.get();
        if (!BorrowStatus.BORROWED.name().equals(borrow.getStatus()) && !BorrowStatus.OVERDUE.name().equals(borrow.getStatus())) {
            throw new RuntimeException("该记录已归还或状态异常");
        }

        equipmentRepository.returnEquipment(borrow.getEquipmentId(), borrow.getQuantity());

        borrow.setActualReturnDate(new Date());
        borrow.setStatus(BorrowStatus.RETURNED.name());

        EquipmentBorrow saved = equipmentBorrowRepository.save(borrow);
        return convertBorrowToDTO(saved);
    }

    @Override
    public List<EquipmentBorrowDTO> getBorrowRecords(Long equipmentId) {
        return equipmentBorrowRepository.findByEquipmentId(equipmentId).stream()
            .map(this::convertBorrowToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<EquipmentBorrowDTO> getStudentBorrowRecords(Long studentId) {
        return equipmentBorrowRepository.findByStudentId(studentId).stream()
            .map(this::convertBorrowToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<EquipmentBorrowDTO> getOverdueBorrows() {
        return equipmentBorrowRepository.findOverdueBorrows(new Date()).stream()
            .map(this::convertBorrowToDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void checkOverdueBorrows() {
        equipmentBorrowRepository.markOverdueBorrows(new Date());
    }

    @Override
    public void sendOverdueReminder() {
        List<EquipmentBorrow> overdueBorrows = equipmentBorrowRepository.findOverdueBorrows(new Date());

        for (EquipmentBorrow borrow : overdueBorrows) {
            Optional<Student> student = studentRepository.findById(borrow.getStudentId());
            Optional<Equipment> equipment = equipmentRepository.findById(borrow.getEquipmentId());

            if (student.isPresent() && equipment.isPresent()) {
                System.out.println("发送逾期提醒给: " + student.get().getName() +
                    " (" + student.get().getPhone() + ")" +
                    " - 器材: " + equipment.get().getName() +
                    " - 逾期" + borrow.getOverdueDays() + "天");
            }
        }
    }

    @Override
    @Transactional
    public EquipmentRepairDTO reportRepair(EquipmentRepairDTO dto) {
        Optional<Equipment> equipmentOpt = equipmentRepository.findById(dto.getEquipmentId());
        if (!equipmentOpt.isPresent()) {
            throw new RuntimeException("器材不存在");
        }

        Equipment equipment = equipmentOpt.get();

        EquipmentRepair repair = new EquipmentRepair();
        BeanUtils.copyProperties(dto, repair);
        repair.setDamageDate(new Date());
        repair.setStatus(RepairStatus.PENDING.name());

        EquipmentRepair saved = equipmentRepairRepository.save(repair);

        equipmentRepository.markAsDamaged(dto.getEquipmentId(), dto.getQuantity());

        return convertRepairToDTO(saved);
    }

    @Override
    @Transactional
    public EquipmentRepairDTO handleRepair(Long repairId, String handler, String result, Double cost) {
        Optional<EquipmentRepair> repairOpt = equipmentRepairRepository.findById(repairId);
        if (!repairOpt.isPresent()) {
            throw new RuntimeException("报修记录不存在");
        }

        EquipmentRepair repair = repairOpt.get();
        repair.setHandler(handler);
        repair.setRepairResult(result);
        repair.setRepairCost(cost);
        repair.setRepairDate(new Date());
        repair.setStatus(RepairStatus.COMPLETED.name());

        EquipmentRepair saved = equipmentRepairRepository.save(repair);

        equipmentRepository.completeMaintenance(repair.getEquipmentId(), repair.getQuantity());

        return convertRepairToDTO(saved);
    }

    @Override
    public List<EquipmentRepairDTO> getRepairRecords(Long equipmentId) {
        return equipmentRepairRepository.findByEquipmentId(equipmentId).stream()
            .map(this::convertRepairToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<EquipmentRepairDTO> getPendingRepairs() {
        return equipmentRepairRepository.findPendingRepairs().stream()
            .map(this::convertRepairToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public void exportAnnualReport(int year, HttpServletResponse response) throws IOException {
        Calendar cal = Calendar.getInstance();
        cal.set(year, Calendar.JANUARY, 1, 0, 0, 0);
        Date startDate = cal.getTime();
        cal.set(year, Calendar.DECEMBER, 31, 23, 59, 59);
        Date endDate = cal.getTime();

        Workbook workbook = new XSSFWorkbook();

        Sheet summarySheet = workbook.createSheet("年度汇总");
        createAnnualSummarySheet(summarySheet, year);

        Sheet borrowSheet = workbook.createSheet("借用统计");
        createAnnualBorrowSheet(borrowSheet, startDate, endDate);

        Sheet repairSheet = workbook.createSheet("维修统计");
        createAnnualRepairSheet(repairSheet, startDate, endDate);

        Sheet equipmentSheet = workbook.createSheet("器材清单");
        createEquipmentSheet(equipmentSheet);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
            URLEncoder.encode("器材年度报告_" + year + ".xlsx", "UTF-8"));

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @Override
    public EquipmentStatisticsDTO getEquipmentStatistics() {
        EquipmentStatisticsDTO dto = new EquipmentStatisticsDTO();

        dto.setTotalEquipment(equipmentRepository.count());
        dto.setTotalQuantity(equipmentRepository.sumTotalQuantity());
        dto.setBorrowedQuantity(equipmentRepository.sumBorrowedQuantity());
        dto.setAvailableQuantity(dto.getTotalQuantity() - dto.getBorrowedQuantity());
        dto.setLowStockCount(equipmentRepository.findLowStockEquipment().size());
        dto.setOverdueBorrowCount((long) equipmentBorrowRepository.findOverdueBorrows(new Date()).size());
        dto.setPendingRepairCount((long) equipmentRepairRepository.findPendingRepairs().size());

        Map<String, Long> categoryDist = new HashMap<>();
        for (Object[] obj : equipmentRepository.countByCategory()) {
            categoryDist.put((String) obj[0], (Long) obj[1]);
        }
        dto.setCategoryDistribution(categoryDist);

        return dto;
    }

    private String generateEquipmentCode() {
        return "EQ" + System.currentTimeMillis();
    }

    private EquipmentDTO convertToDTO(Equipment equipment) {
        EquipmentDTO dto = new EquipmentDTO();
        BeanUtils.copyProperties(equipment, dto);
        dto.setIsLowStock(equipment.getAvailableQuantity() <= equipment.getWarningThreshold());
        return dto;
    }

    private EquipmentBorrowDTO convertBorrowToDTO(EquipmentBorrow borrow) {
        EquipmentBorrowDTO dto = new EquipmentBorrowDTO();
        BeanUtils.copyProperties(borrow, dto);

        Optional<Equipment> equipment = equipmentRepository.findById(borrow.getEquipmentId());
        if (equipment.isPresent()) {
            dto.setEquipmentName(equipment.get().getName());
            dto.setEquipmentCode(equipment.get().getCode());
        }

        Optional<Student> student = studentRepository.findById(borrow.getStudentId());
        if (student.isPresent()) {
            dto.setStudentNo(student.get().getStudentNo());
            dto.setStudentName(student.get().getName());
        }

        return dto;
    }

    private EquipmentRepairDTO convertRepairToDTO(EquipmentRepair repair) {
        EquipmentRepairDTO dto = new EquipmentRepairDTO();
        BeanUtils.copyProperties(repair, dto);

        Optional<Equipment> equipment = equipmentRepository.findById(repair.getEquipmentId());
        if (equipment.isPresent()) {
            dto.setEquipmentName(equipment.get().getName());
            dto.setEquipmentCode(equipment.get().getCode());
        }

        if (repair.getReporterId() != null) {
            Optional<Student> student = studentRepository.findById(repair.getReporterId());
            if (student.isPresent()) {
                dto.setReporterName(student.get().getName());
            }
        }

        return dto;
    }

    private void createAnnualSummarySheet(Sheet sheet, int year) {
        EquipmentStatisticsDTO stats = getEquipmentStatistics();

        Row row0 = sheet.createRow(0);
        row0.createCell(0).setCellValue("年度");
        row0.createCell(1).setCellValue(year);

        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("器材种类数");
        row1.createCell(1).setCellValue(stats.getTotalEquipment());

        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("器材总数量");
        row2.createCell(1).setCellValue(stats.getTotalQuantity());

        Row row3 = sheet.createRow(3);
        row3.createCell(0).setCellValue("借出数量");
        row3.createCell(1).setCellValue(stats.getBorrowedQuantity());

        Row row4 = sheet.createRow(4);
        row4.createCell(0).setCellValue("可用数量");
        row4.createCell(1).setCellValue(stats.getAvailableQuantity());

        Row row5 = sheet.createRow(5);
        row5.createCell(0).setCellValue("库存不足种类数");
        row5.createCell(1).setCellValue(stats.getLowStockCount());

        Row row6 = sheet.createRow(6);
        row6.createCell(0).setCellValue("逾期借用数");
        row6.createCell(1).setCellValue(stats.getOverdueBorrowCount());

        Row row7 = sheet.createRow(7);
        row7.createCell(0).setCellValue("待处理维修数");
        row7.createCell(1).setCellValue(stats.getPendingRepairCount());
    }

    private void createAnnualBorrowSheet(Sheet sheet, Date startDate, Date endDate) {
        String[] headers = {"器材名称", "器材编号", "借用次数", "归还次数", "逾期次数"};

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        List<Object[]> stats = equipmentBorrowRepository.findMostBorrowedEquipment(startDate, endDate);

        int rowNum = 1;
        for (Object[] obj : stats) {
            Long equipmentId = (Long) obj[0];
            Long borrowCount = (Long) obj[1];

            Optional<Equipment> equipment = equipmentRepository.findById(equipmentId);
            if (equipment.isPresent()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(equipment.get().getName());
                row.createCell(1).setCellValue(equipment.get().getCode());
                row.createCell(2).setCellValue(borrowCount);
                row.createCell(3).setCellValue(borrowCount);
                row.createCell(4).setCellValue(0);
            }
        }
    }

    private void createAnnualRepairSheet(Sheet sheet, Date startDate, Date endDate) {
        String[] headers = {"器材名称", "器材编号", "维修次数", "维修费用", "损坏原因"};

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        List<Object[]> stats = equipmentRepairRepository.findRepairStatistics(startDate, endDate);

        int rowNum = 1;
        for (Object[] obj : stats) {
            Long equipmentId = (Long) obj[0];
            Long repairCount = (Long) obj[1];
            Double totalCost = (Double) obj[2];

            Optional<Equipment> equipment = equipmentRepository.findById(equipmentId);
            if (equipment.isPresent()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(equipment.get().getName());
                row.createCell(1).setCellValue(equipment.get().getCode());
                row.createCell(2).setCellValue(repairCount);
                row.createCell(3).setCellValue(totalCost != null ? totalCost : 0);
                row.createCell(4).setCellValue("-");
            }
        }
    }

    private void createEquipmentSheet(Sheet sheet) {
        String[] headers = {"器材名称", "器材编号", "类别", "总数", "可用", "借出", "损坏", "维修中", "存放位置", "状态"};

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        List<EquipmentDTO> equipments = getAllEquipment();

        int rowNum = 1;
        for (EquipmentDTO dto : equipments) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(dto.getName());
            row.createCell(1).setCellValue(dto.getCode());
            row.createCell(2).setCellValue(dto.getCategory());
            row.createCell(3).setCellValue(dto.getTotalQuantity());
            row.createCell(4).setCellValue(dto.getAvailableQuantity());
            row.createCell(5).setCellValue(dto.getBorrowedQuantity());
            row.createCell(6).setCellValue(dto.getDamagedQuantity());
            row.createCell(7).setCellValue(dto.getMaintenanceQuantity());
            row.createCell(8).setCellValue(dto.getLocation());
            row.createCell(9).setCellValue(dto.getStatus());
        }
    }
}
