package com.codtech.sms.service;

import com.codtech.sms.model.Department;
import com.codtech.sms.model.Student;
import com.codtech.sms.model.StudentStatus;

import java.util.List;
import java.util.Map;

/**
 * Business logic contract for managing student records and dashboard statistics.
 */
public interface StudentService {

    List<Student> getAllStudents();

    List<Student> searchAndFilter(String keyword, Department department, StudentStatus status);

    Student getStudentById(Long id);

    Student createStudent(Student student);

    Student updateStudent(Long id, Student updatedDetails);

    Student updateStudentStatus(Long id, StudentStatus status);

    void deleteStudent(Long id);

    List<Student> getRecentlyAddedStudents();

    Map<String, Object> getDashboardStats();

    String generateUniqueStudentId();
}
