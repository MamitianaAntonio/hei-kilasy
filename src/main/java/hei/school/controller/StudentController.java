package hei.school.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import hei.school.service.StudentService;

@RestController
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/students")
    public List<Map<String, Object>> list() {
        return studentService.list().stream().map(student -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", student.id());
            row.put("reference", student.reference());
            row.put("full_name", student.fullName());
            row.put("email", student.email());
            row.put("phone", student.phone());
            row.put("cohort", student.cohort());
            return row;
        }).toList();
    }

    @GetMapping("/students/{id}/transcript")
    public Map<String, Object> transcript(@PathVariable long id) {
        return studentService.transcript(id);
    }
}
