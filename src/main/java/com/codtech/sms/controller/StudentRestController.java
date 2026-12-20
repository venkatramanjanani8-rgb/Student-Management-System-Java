package com.codtech.sms.controller;

import com.codtech.sms.model.Department;
import com.codtech.sms.model.Student;
import com.codtech.sms.model.StudentStatus;
import com.codtech.sms.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST API controller exposing JSON endpoints under /api/students
 * alongside the server-rendered Thymeleaf interface.
 */
@RestController
@RequestMapping("/api/students")
public class StudentRestController {

    private final StudentService studentService;

    public StudentRestController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public List<Student> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Department department,
            @RequestParam(required = false) StudentStatus status) {
        return studentService.searchAndFilter(keyword, department, status);
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return studentService.getDashboardStats();
    }

    @GetMapping("/recent")
    public List<Student> recent() {
        return studentService.getRecentlyAddedStudents();
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        Student created = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student student) {
        return studentService.updateStudent(id, student);
    }

    @PatchMapping("/{id}/status")
    public Student updateStatus(@PathVariable Long id, @RequestParam StudentStatus status) {
        return studentService.updateStudentStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
