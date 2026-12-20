package com.codtech.sms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the CODTECH IT Solutions Student Management System.
 * Launches the embedded Tomcat server on port 8080 with Spring MVC,
 * Thymeleaf templates, Spring Data JPA, and persistent H2 storage.
 */
@SpringBootApplication
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
    }
}
