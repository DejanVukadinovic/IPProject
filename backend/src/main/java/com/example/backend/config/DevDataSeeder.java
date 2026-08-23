package com.example.backend.config;

import com.example.backend.entities.Company;
import com.example.backend.entities.Student;
import com.example.backend.entities.Technology;
import com.example.backend.enums.UserRole;
import com.example.backend.repositories.InternshipRepository;
import com.example.backend.repositories.TechnologyRepository;
import com.example.backend.services.CompanyService;
import com.example.backend.services.InternshipService;
import com.example.backend.services.StudentService;
import com.example.backend.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.util.Set;

@Configuration
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DevDataSeeder {

    public static final String FACULTY_EMAIL = "faculty@internships.local";
    public static final String COMPANY_EMAIL = "company@internships.local";
    public static final String STUDENT_EMAIL = "student@internships.local";
    public static final String PASSWORD = "DevPassword123!";

    private final UserService userService;
    private final CompanyService companyService;
    private final StudentService studentService;
    private final TechnologyRepository technologyRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipService internshipService;

    @Bean
    CommandLineRunner seedDevelopmentData() {
        return args -> {
            seedFaculty();
            Company company = seedCompany();
            Student student = seedStudent();
            Technology java = seedTechnology("Java");
            Technology springBoot = seedTechnology("Spring Boot");
            Technology react = seedTechnology("React");
            seedInternships(company, java, springBoot, react);

            log.info("Development data is ready. Faculty={}, Company={}, Student={}",
                    FACULTY_EMAIL, COMPANY_EMAIL, STUDENT_EMAIL);
            log.info("Development password for all seeded accounts: {}", PASSWORD);
        };
    }

    private void seedFaculty() {
        if (userService.findByEmail(FACULTY_EMAIL).isEmpty()) {
            userService.create(FACULTY_EMAIL, PASSWORD, UserRole.FACULTY);
        }
    }

    private Company seedCompany() {
        return userService.findByEmail(COMPANY_EMAIL)
                .map(user -> companyService.getByUserId(user.getId()))
                .orElseGet(() -> companyService.create(COMPANY_EMAIL, PASSWORD, "TechNova d.o.o."));
    }

    private Student seedStudent() {
        return userService.findByEmail(STUDENT_EMAIL)
                .map(user -> studentService.getByUserId(user.getId()))
                .orElseGet(() -> studentService.create(STUDENT_EMAIL, PASSWORD, "Ana", "Anic"));
    }

    private Technology seedTechnology(String name) {
        return technologyRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> technologyRepository.save(Technology.builder().name(name).build()));
    }

    private void seedInternships(Company company, Technology java, Technology springBoot, Technology react) {
        if (!internshipRepository.findByCompanyId(company.getId()).isEmpty()) {
            return;
        }
        internshipService.create(
                company.getId(),
                "Backend Java Intern",
                "Build REST APIs with Spring Boot and PostgreSQL.",
                "Hybrid work, mentor support included.",
                LocalDate.now().plusWeeks(2),
                LocalDate.now().plusMonths(3),
                Set.of(java.getId(), springBoot.getId())
        );
        internshipService.create(
                company.getId(),
                "Frontend React Intern",
                "Develop responsive interfaces for the internship platform.",
                "Remote work is available.",
                LocalDate.now().plusWeeks(3),
                LocalDate.now().plusMonths(3),
                Set.of(react.getId())
        );
    }
}
