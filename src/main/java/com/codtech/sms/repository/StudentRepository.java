package com.codtech.sms.repository;

import com.codtech.sms.model.Department;
import com.codtech.sms.model.Student;
import com.codtech.sms.model.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Student records.
 * Provides CRUD operations, search/filter queries, and dashboard aggregations.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByStudentId(String studentId);

    Optional<Student> findByStudentId(String studentId);

    long countByStatus(StudentStatus status);

    long countByDepartment(Department department);

    /** Returns the 5 most recently added students for the dashboard widget. */
    List<Student> findTop5ByOrderByCreatedAtDescIdDesc();

    /** Returns all students ordered newest first. */
    List<Student> findAllByOrderByCreatedAtDescIdDesc();

    /** Returns existing student IDs starting with a given year prefix (e.g., STU-2026-). */
    @Query("SELECT s.studentId FROM Student s WHERE s.studentId LIKE CONCAT(:prefix, '%')")
    List<String> findStudentIdsByPrefix(@Param("prefix") String prefix);

    /**
     * Multi-criteria search and filter query.
     * Any parameter left null/blank is ignored.
     */
    @Query("""
            SELECT s FROM Student s
            WHERE (:keyword IS NULL OR :keyword = '' OR
                   LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(s.studentId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:department IS NULL OR s.department = :department)
              AND (:status IS NULL OR s.status = :status)
            ORDER BY s.createdAt DESC, s.id DESC
            """)
    List<Student> searchStudents(
            @Param("keyword") String keyword,
            @Param("department") Department department,
            @Param("status") StudentStatus status
    );
}
