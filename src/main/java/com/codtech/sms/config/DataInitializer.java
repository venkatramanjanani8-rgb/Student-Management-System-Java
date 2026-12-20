package com.codtech.sms.config;

import com.codtech.sms.model.Department;
import com.codtech.sms.model.Student;
import com.codtech.sms.model.StudentStatus;
import com.codtech.sms.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds realistic sample student records on first launch.
 * Checks repository count first so existing records are preserved across restarts.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private final StudentRepository studentRepository;

    public DataInitializer(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0) {
            log.info("Database already contains {} student records. Skipping seed data.", studentRepository.count());
            return;
        }

        List<Student> sampleStudents = List.of(
                new Student("STU-2026-0001", "Aarav Sharma", "aarav.sharma@college.edu", "+91 98765 43210",
                        Department.CSE, "B.Tech Computer Science", "3rd Year", LocalDate.of(2024, 8, 5),
                        StudentStatus.ACTIVE, "14 Residency Road, Bengaluru, Karnataka", "Rajesh Sharma", "+91 98765 11001"),
                new Student("STU-2026-0002", "Priya Nair", "priya.nair@college.edu", "+91 98450 22314",
                        Department.IT, "B.Tech Information Technology", "4th Year", LocalDate.of(2023, 8, 12),
                        StudentStatus.ACTIVE, "28 Marine Drive, Kochi, Kerala", "Suresh Nair", "+91 98450 11002"),
                new Student("STU-2026-0003", "Rohan Kulkarni", "rohan.kulkarni@college.edu", "+91 97654 33890",
                        Department.ECE, "B.E. Electronics & Communication", "Graduated", LocalDate.of(2021, 9, 1),
                        StudentStatus.GRADUATED, "56 FC Road, Pune, Maharashtra", "Mahesh Kulkarni", "+91 97654 11003"),
                new Student("STU-2026-0004", "Ananya Reddy", "ananya.reddy@college.edu", "+91 99001 44512",
                        Department.CSE, "B.Tech Computer Science", "2nd Year", LocalDate.of(2025, 7, 22),
                        StudentStatus.ACTIVE, "9 Banjara Hills, Hyderabad, Telangana", "Venkat Reddy", "+91 99001 11004"),
                new Student("STU-2026-0005", "Karthik Menon", "karthik.menon@college.edu", "+91 94440 55678",
                        Department.MECH, "B.E. Mechanical Engineering", "3rd Year", LocalDate.of(2024, 8, 10),
                        StudentStatus.ON_HOLD, "102 Anna Nagar, Chennai, Tamil Nadu", "Hari Menon", "+91 94440 11005"),
                new Student("STU-2026-0006", "Sneha Iyer", "sneha.iyer@college.edu", "+91 98861 66742",
                        Department.IT, "B.Tech Information Technology", "Graduated", LocalDate.of(2021, 8, 18),
                        StudentStatus.GRADUATED, "41 Adyar Main Road, Chennai, Tamil Nadu", "Subramanian Iyer", "+91 98861 11006"),
                new Student("STU-2026-0007", "Vikram Desai", "vikram.desai@college.edu", "+91 98250 77891",
                        Department.EEE, "B.E. Electrical & Electronics", "2nd Year", LocalDate.of(2025, 8, 2),
                        StudentStatus.ACTIVE, "17 CG Road, Ahmedabad, Gujarat", "Nitin Desai", "+91 98250 11007"),
                new Student("STU-2026-0008", "Meera Krishnan", "meera.krishnan@college.edu", "+91 96320 88914",
                        Department.CSE, "B.Tech Computer Science", "1st Year", LocalDate.of(2026, 8, 4),
                        StudentStatus.ACTIVE, "73 Indiranagar, Bengaluru, Karnataka", "Krishnan Rao", "+91 96320 11008"),
                new Student("STU-2026-0009", "Arjun Verma", "arjun.verma@college.edu", "+91 98110 99023",
                        Department.ECE, "B.E. Electronics & Communication", "3rd Year", LocalDate.of(2024, 7, 30),
                        StudentStatus.ACTIVE, "64 Sector 18, Noida, Uttar Pradesh", "Deepak Verma", "+91 98110 11009"),
                new Student("STU-2026-0010", "Divya Patel", "divya.patel@college.edu", "+91 97240 12398",
                        Department.EEE, "B.E. Electrical & Electronics", "4th Year", LocalDate.of(2023, 8, 14),
                        StudentStatus.ON_HOLD, "22 Alkapuri, Vadodara, Gujarat", "Sanjay Patel", "+91 97240 11010"),
                new Student("STU-2026-0011", "Siddharth Joshi", "siddharth.joshi@college.edu", "+91 98220 23487",
                        Department.MECH, "B.E. Mechanical Engineering", "Graduated", LocalDate.of(2022, 8, 20),
                        StudentStatus.GRADUATED, "88 Shivajinagar, Pune, Maharashtra", "Prakash Joshi", "+91 98220 11011"),
                new Student("STU-2026-0012", "Kavya Subramanian", "kavya.subramanian@college.edu", "+91 94431 34576",
                        Department.IT, "B.Tech Information Technology", "1st Year", LocalDate.of(2026, 8, 11),
                        StudentStatus.ACTIVE, "19 RS Puram, Coimbatore, Tamil Nadu", "Senthil Subramanian", "+91 94431 11012")
        );

        studentRepository.saveAll(sampleStudents);
        log.info("Seeded {} demonstration student records into H2 database.", sampleStudents.size());
    }
}
