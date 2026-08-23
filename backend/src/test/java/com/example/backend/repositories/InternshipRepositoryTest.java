package com.example.backend.repositories;

import com.example.backend.entities.*;
import com.example.backend.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;


import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class InternshipRepositoryTest {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TechnologyRepository technologyRepository;

    @Test
    void searchesInternshipByTitleAndTechnology() {
        User companyUser = userRepository.save(User.builder()
                .email("company@test.com")
                .passwordHash("hash")
                .role(UserRole.COMPANY)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build());

        Company company = companyRepository.save(Company.builder()
                .user(companyUser)
                .name("Tech Corp")
                .active(true)
                .build());

        Technology java = technologyRepository.save(
                Technology.builder().name("Java").build()
        );

        Internship internship = Internship.builder()
                .company(company)
                .title("Backend Internship")
                .description("Spring Boot internship")
                .conditionsText(null)
                .active(true)
                .createdAt(LocalDateTime.now())
                .technologies(Set.of(java))
                .build();

        internshipRepository.save(internship);

        assertThat(internshipRepository.findByTitleContainingIgnoreCase("backend"))
                .hasSize(1);

        assertThat(internshipRepository.findByTechnologiesId(java.getId()))
                .hasSize(1);
    }
}