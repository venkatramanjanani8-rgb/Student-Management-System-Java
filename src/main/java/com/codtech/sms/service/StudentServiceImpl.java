package com.codtech.sms.service;

import com.codtech.sms.exception.DuplicateEmailException;
import com.codtech.sms.exception.ResourceNotFoundException;
import com.codtech.sms.model.Department;
import com.codtech.sms.model.Student;
import com.codtech.sms.model.StudentStatus;
import com.codtech.sms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service implementation containing student CRUD logic, duplicate email checks,
 * unique student ID generation, and dashboard metric calculations.
 */
@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAllByOrderByCreatedAtDescIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> searchAndFilter(String keyword, Department department, StudentStatus status) {
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return studentRepository.searchStudents(normalizedKeyword, department, status);
    }

    @Override
    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student record with ID " + id + " was not found."));
    }

    @Override
    public Student createStudent(Student student) {
        String normalizedEmail = student.getEmail().trim().toLowerCase();
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("A student with the email address '" + normalizedEmail + "' already exists.");
        }

        student.setEmail(normalizedEmail);
        student.setStudentId(generateUniqueStudentId());
        if (student.getStatus() == null) {
            student.setStatus(StudentStatus.ACTIVE);
        }
        return studentRepository.save(student);
    }

    @Override
    public Student updateStudent(Long id, Student updatedDetails) {
        Student existing = getStudentById(id);

        String normalizedEmail = updatedDetails.getEmail().trim().toLowerCase();
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateEmailException("Another student is already registered with '" + normalizedEmail + "'.");
        }

        existing.setFullName(updatedDetails.getFullName().trim());
        existing.setEmail(normalizedEmail);
        existing.setPhone(updatedDetails.getPhone().trim());
        existing.setDepartment(updatedDetails.getDepartment());
        existing.setCourse(updatedDetails.getCourse().trim());
        existing.setYearOfStudy(updatedDetails.getYearOfStudy());
        existing.setDateOfAdmission(updatedDetails.getDateOfAdmission());
        existing.setStatus(updatedDetails.getStatus());
        existing.setAddress(updatedDetails.getAddress());
        existing.setGuardianName(updatedDetails.getGuardianName());
        existing.setGuardianPhone(updatedDetails.getGuardianPhone());

        return studentRepository.save(existing);
    }

    @Override
    public Student updateStudentStatus(Long id, StudentStatus status) {
        Student existing = getStudentById(id);
        existing.setStatus(status);
        return studentRepository.save(existing);
    }

    @Override
    public void deleteStudent(Long id) {
        Student existing = getStudentById(id);
        studentRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getRecentlyAddedStudents() {
        return studentRepository.findTop5ByOrderByCreatedAtDescIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats() {
        long total = studentRepository.count();
        long active = studentRepository.countByStatus(StudentStatus.ACTIVE);
        long graduated = studentRepository.countByStatus(StudentStatus.GRADUATED);
        long onHold = studentRepository.countByStatus(StudentStatus.ON_HOLD);

        Map<String, Long> departmentCounts = new LinkedHashMap<>();
        for (Department dept : Department.values()) {
            departmentCounts.put(dept.getFullName(), studentRepository.countByDepartment(dept));
        }

        double activePct = total == 0 ? 0.0 : roundOneDecimal((active * 100.0) / total);
        double graduatedPct = total == 0 ? 0.0 : roundOneDecimal((graduated * 100.0) / total);
        double onHoldPct = total == 0 ? 0.0 : roundOneDecimal((onHold * 100.0) / total);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalStudents", total);
        stats.put("activeStudents", active);
        stats.put("graduatedStudents", graduated);
        stats.put("onHoldStudents", onHold);
        stats.put("activePercent", activePct);
        stats.put("graduatedPercent", graduatedPct);
        stats.put("onHoldPercent", onHoldPct);
        stats.put("departmentCounts", departmentCounts);
        return stats;
    }

    /**
     * Generates a unique student ID formatted as STU-YYYY-XXXX.
     * Scans existing IDs for the current year so IDs never collide after deletions or restarts.
     */
    @Override
    @Transactional(readOnly = true)
    public String generateUniqueStudentId() {
        String prefix = "STU-" + Year.now().getValue() + "-";
        List<String> existingIds = studentRepository.findStudentIdsByPrefix(prefix);

        int maxNumber = 0;
        for (String code : existingIds) {
            String suffix = code.substring(prefix.length());
            try {
                int parsed = Integer.parseInt(suffix);
                if (parsed > maxNumber) {
                    maxNumber = parsed;
                }
            } catch (NumberFormatException ignored) {
                // Skip non-standard custom suffixes if any exist in the database
            }
        }

        String candidate = String.format("%s%04d", prefix, maxNumber + 1);
        while (studentRepository.existsByStudentId(candidate)) {
            maxNumber++;
            candidate = String.format("%s%04d", prefix, maxNumber + 1);
        }
        return candidate;
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
