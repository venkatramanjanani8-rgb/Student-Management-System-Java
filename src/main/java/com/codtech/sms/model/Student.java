package com.codtech.sms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * JPA Entity mapping to the "students" table in H2 Database.
 * Stores core academic, contact, and status details for each student.
 */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Auto-generated unique student identifier, e.g., STU-2026-0001 */
    @Column(name = "student_id", nullable = false, unique = true, length = 25)
    private String studentId;

    @NotBlank(message = "Full name is required.")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters.")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @NotBlank(message = "Email address is required.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 120, message = "Email address cannot exceed 120 characters.")
    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^[+]?[0-9\\s\\-()]{7,20}$", message = "Please enter a valid phone number (7–20 digits).")
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @NotNull(message = "Please select a department.")
    @Enumerated(EnumType.STRING)
    @Column(name = "department", nullable = false, length = 20)
    private Department department;

    @NotBlank(message = "Course name is required.")
    @Size(max = 80, message = "Course name cannot exceed 80 characters.")
    @Column(name = "course", nullable = false, length = 80)
    private String course;

    @NotBlank(message = "Academic year / year of study is required.")
    @Column(name = "year_of_study", nullable = false, length = 30)
    private String yearOfStudy;

    @NotNull(message = "Date of admission is required.")
    @PastOrPresent(message = "Date of admission cannot be in the future.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_of_admission", nullable = false)
    private LocalDate dateOfAdmission;

    @NotNull(message = "Student status is required.")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StudentStatus status = StudentStatus.ACTIVE;

    @Size(max = 250, message = "Address cannot exceed 250 characters.")
    @Column(name = "address", length = 250)
    private String address;

    @Size(max = 100, message = "Guardian name cannot exceed 100 characters.")
    @Column(name = "guardian_name", length = 100)
    private String guardianName;

    @Size(max = 20, message = "Guardian phone cannot exceed 20 characters.")
    @Column(name = "guardian_phone", length = 20)
    private String guardianPhone;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Student() {
    }

    public Student(String studentId, String fullName, String email, String phone,
                   Department department, String course, String yearOfStudy,
                   LocalDate dateOfAdmission, StudentStatus status,
                   String address, String guardianName, String guardianPhone) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.course = course;
        this.yearOfStudy = yearOfStudy;
        this.dateOfAdmission = dateOfAdmission;
        this.status = status;
        this.address = address;
        this.guardianName = guardianName;
        this.guardianPhone = guardianPhone;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        normalizeFields();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        normalizeFields();
    }

    private void normalizeFields() {
        if (this.email != null) {
            this.email = this.email.trim().toLowerCase();
        }
        if (this.fullName != null) {
            this.fullName = this.fullName.trim();
        }
        if (this.phone != null) {
            this.phone = this.phone.trim();
        }
        if (this.course != null) {
            this.course = this.course.trim();
        }
    }

    /** Convenience helper returning two-letter avatar initials for the UI. */
    public String getInitials() {
        if (fullName == null || fullName.isBlank()) {
            return "ST";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(String yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public LocalDate getDateOfAdmission() {
        return dateOfAdmission;
    }

    public void setDateOfAdmission(LocalDate dateOfAdmission) {
        this.dateOfAdmission = dateOfAdmission;
    }

    public StudentStatus getStatus() {
        return status;
    }

    public void setStatus(StudentStatus status) {
        this.status = status;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
    }

    public String getGuardianPhone() {
        return guardianPhone;
    }

    public void setGuardianPhone(String guardianPhone) {
        this.guardianPhone = guardianPhone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
