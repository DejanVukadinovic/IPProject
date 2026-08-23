package com.example.backend.repositories;

import com.example.backend.entities.Technology;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TechnologyRepositoryTest {

    @Autowired
    private TechnologyRepository technologyRepository;

    @Test
    void findsTechnologyByNameSearch() {
        technologyRepository.save(Technology.builder().name("Spring Boot").build());
        technologyRepository.save(Technology.builder().name("React").build());

        List<Technology> result =
                technologyRepository.findByNameContainingIgnoreCase("spring");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Spring Boot");
    }

    @Test
    void detectsExistingNameIgnoringCase() {
        technologyRepository.save(Technology.builder().name("Java").build());

        assertThat(technologyRepository.existsByNameIgnoreCase("java")).isTrue();
    }
}