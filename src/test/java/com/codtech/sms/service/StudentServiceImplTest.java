package com.codtech.sms.service;

import com.codtech.sms.exception.DuplicateEmailException;
import com.codtech.sms.model.Department;
import com.codtech.sms.model.Student;
import com.codtech.sms.model.StudentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests verifying CRUD operations, unique ID generation,
 * duplicate email protection, and dashboard statistics calculations.
 */
@SpringBootTest
@Transactional
class StudentServiceImplTest {

    @Autowired
    private StudentService studentService;

    @Test
    void shouldCreateStudentWithUniqueIdAndPreventDuplicateEmail() {
        Student student = new Student(
                null,
                "Test Student",
                "unique.test.student@college.edu",
                "+91 98765 00112",
                Department.CSE,
                "B.Tech Computer Science",
                "2nd Year",
                LocalDate.of(2025, 8, 1),
                StudentStatus.ACTIVE,
                "Bengaluru",
                "Parent Name",
                "+91 98765 00113"
        );

        Student saved = studentService.createStudent(student);
        assertNotNull(saved.getId());
        assertNotNull(saved.getStudentId());
        assertTrue(saved.getStudentId().startsWith("STU-"));

        Student duplicate = new Student(
                null,
                "Duplicate Email Student",
                "UNIQUE.TEST.STUDENT@college.edu",
                "+91 98765 00114",
                Department.IT,
                "B.Tech Information Technology",
                "1st Year",
                LocalDate.of(2025, 8, 1),
                StudentStatus.ACTIVE,
                "",
                "",
                ""
        );

        assertThrows(DuplicateEmailException.class, () -> studentService.createStudent(duplicate));
    }

    @Test
    void shouldCalculateDashboardStatsCorrectly() {
        Map<String, Object> stats = studentService.getDashboardStats();
        long total = (long) stats.get("totalStudents");
        long active = (long) stats.get("activeStudents");
        long graduated = (long) stats.get("graduatedStudents");
        long onHold = (long) stats.get("onHoldStudents");

        assertEquals(total, active + graduated + onHold);
    }
}
