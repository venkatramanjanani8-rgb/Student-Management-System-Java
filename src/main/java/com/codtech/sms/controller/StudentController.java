package com.codtech.sms.controller;

import com.codtech.sms.exception.DuplicateEmailException;
import com.codtech.sms.model.Department;
import com.codtech.sms.model.Student;
import com.codtech.sms.model.StudentStatus;
import com.codtech.sms.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * Spring MVC controller managing all Thymeleaf pages for Student CRUD,
 * search, filtering, status updates, and profile viewing.
 */
@Controller
@RequestMapping("/students")
public class StudentController {

    private static final List<String> YEARS_OF_STUDY = List.of(
            "1st Year",
            "2nd Year",
            "3rd Year",
            "4th Year",
            "Graduated"
    );

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String listStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Department department,
            @RequestParam(required = false) StudentStatus status,
            Model model) {

        List<Student> students = studentService.searchAndFilter(keyword, department, status);

        model.addAttribute("students", students);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedDepartment", department);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("departments", Department.values());
        model.addAttribute("statuses", StudentStatus.values());
        model.addAttribute("activePage", "students");
        model.addAttribute("pageTitle", "Student Management");
        return "students/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Student student = new Student();
        student.setDateOfAdmission(LocalDate.now());
        student.setStatus(StudentStatus.ACTIVE);
        student.setStudentId(studentService.generateUniqueStudentId());

        populateFormOptions(model);
        model.addAttribute("student", student);
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "add");
        model.addAttribute("pageTitle", "Add Student");
        return "students/form";
    }

    @PostMapping("/add")
    public String addStudent(
            @Valid @ModelAttribute("student") Student student,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            populateFormOptions(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "add");
            model.addAttribute("pageTitle", "Add Student");
            return "students/form";
        }

        try {
            Student saved = studentService.createStudent(student);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Student " + saved.getFullName() + " (" + saved.getStudentId() + ") was added successfully.");
            return "redirect:/students";
        } catch (DuplicateEmailException ex) {
            bindingResult.rejectValue("email", "duplicate.email", ex.getMessage());
            populateFormOptions(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "add");
            model.addAttribute("pageTitle", "Add Student");
            return "students/form";
        }
    }

    @GetMapping("/{id}")
    public String viewStudent(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        model.addAttribute("student", student);
        model.addAttribute("statuses", StudentStatus.values());
        model.addAttribute("activePage", "students");
        model.addAttribute("pageTitle", student.getFullName());
        return "students/view";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        populateFormOptions(model);
        model.addAttribute("student", student);
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "students");
        model.addAttribute("pageTitle", "Edit Student");
        return "students/form";
    }

    @PostMapping("/{id}/edit")
    public String updateStudent(
            @PathVariable Long id,
            @Valid @ModelAttribute("student") Student student,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            student.setId(id);
            populateFormOptions(model);
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "students");
            model.addAttribute("pageTitle", "Edit Student");
            return "students/form";
        }

        try {
            Student updated = studentService.updateStudent(id, student);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Updated record for " + updated.getFullName() + " (" + updated.getStudentId() + ").");
            return "redirect:/students/" + updated.getId();
        } catch (DuplicateEmailException ex) {
            student.setId(id);
            bindingResult.rejectValue("email", "duplicate.email", ex.getMessage());
            populateFormOptions(model);
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "students");
            model.addAttribute("pageTitle", "Edit Student");
            return "students/form";
        }
    }

    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam StudentStatus status,
            @RequestParam(required = false, defaultValue = "profile") String returnTo,
            RedirectAttributes redirectAttributes) {

        Student updated = studentService.updateStudentStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage",
                "Status for " + updated.getFullName() + " changed to " + status.getDisplayName() + ".");

        if ("list".equals(returnTo)) {
            return "redirect:/students";
        }
        return "redirect:/students/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Student existing = studentService.getStudentById(id);
        studentService.deleteStudent(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Deleted student record " + existing.getFullName() + " (" + existing.getStudentId() + ").");
        return "redirect:/students";
    }

    private void populateFormOptions(Model model) {
        model.addAttribute("departments", Department.values());
        model.addAttribute("statuses", StudentStatus.values());
        model.addAttribute("yearsOfStudy", YEARS_OF_STUDY);
    }
}
