package com.example.backend.repositories;

import com.example.backend.entities.Company;
import com.example.backend.entities.User;
import com.example.backend.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CompanyRepositoryTest {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void searchesCompanyByName() {
        User user = userRepository.save(User.builder()
                .email("company@test.com")
                .passwordHash("hash")
                .role(UserRole.COMPANY)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build());

        companyRepository.save(Company.builder()
                .user(user)
                .name("Lanaco")
                .active(true)
                .build());

        List<Company> result = companyRepository.findByNameContainingIgnoreCase("lana");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Lanaco");
    }
}