package dangod.springboot.module.sports.controller;

import dangod.springboot.module.sports.dto.StudentDTO;
import dangod.springboot.module.sports.entity.Student;
import dangod.springboot.module.sports.repository.StudentRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sports/student")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping
    public ResponseEntity<StudentDTO> addStudent(@RequestBody StudentDTO dto) {
        Student student = new Student();
        BeanUtils.copyProperties(dto, student);
        Student saved = studentRepository.save(student);
        
        StudentDTO result = new StudentDTO();
        BeanUtils.copyProperties(saved, result);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(@PathVariable Long id, @RequestBody StudentDTO dto) {
        Optional<Student> optional = studentRepository.findById(id);
        if (!optional.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        Student student = optional.get();
        BeanUtils.copyProperties(dto, student, "id", "createTime");
        Student saved = studentRepository.save(student);
        
        StudentDTO result = new StudentDTO();
        BeanUtils.copyProperties(saved, result);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable Long id) {
        Optional<Student> optional = studentRepository.findById(id);
        if (!optional.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        StudentDTO dto = new StudentDTO();
        BeanUtils.copyProperties(optional.get(), dto);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/no/{studentNo}")
    public ResponseEntity<StudentDTO> getStudentByNo(@PathVariable String studentNo) {
        Optional<Student> optional = studentRepository.findByStudentNo(studentNo);
        if (!optional.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        StudentDTO dto = new StudentDTO();
        BeanUtils.copyProperties(optional.get(), dto);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<StudentDTO>> getAllStudents() {
        List<StudentDTO> result = studentRepository.findAll().stream().map(student -> {
            StudentDTO dto = new StudentDTO();
            BeanUtils.copyProperties(student, dto);
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<List<StudentDTO>> getStudentsByClass(@PathVariable Long classId) {
        List<StudentDTO> result = studentRepository.findByClassId(classId).stream().map(student -> {
            StudentDTO dto = new StudentDTO();
            BeanUtils.copyProperties(student, dto);
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/grade/{grade}")
    public ResponseEntity<List<StudentDTO>> getStudentsByGrade(@PathVariable String grade) {
        List<StudentDTO> result = studentRepository.findByGrade(grade).stream().map(student -> {
            StudentDTO dto = new StudentDTO();
            BeanUtils.copyProperties(student, dto);
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/weak")
    public ResponseEntity<List<StudentDTO>> getWeakStudents() {
        List<StudentDTO> result = studentRepository.findByIsWeak(true).stream().map(student -> {
            StudentDTO dto = new StudentDTO();
            BeanUtils.copyProperties(student, dto);
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable Long id) {
        studentRepository.deleteById(id);
        Map<String, String> result = new HashMap<>();
        result.put("message", "学生删除成功");
        return ResponseEntity.ok(result);
    }
}
