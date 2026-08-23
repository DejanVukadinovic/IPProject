package com.example.backend.services;

import com.example.backend.entities.Company;
import com.example.backend.entities.Internship;
import com.example.backend.entities.Technology;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.InternshipRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InternshipServiceTest {

    @Mock
    private InternshipRepository internshipRepository;

    @Mock
    private CompanyService companyService;

    @Mock
    private TechnologyService technologyService;

    @InjectMocks
    private InternshipService internshipService;

    @Test
    void findAllWithoutSearchReturnsAll() {
        when(internshipRepository.findAll()).thenReturn(List.of(Internship.builder().id(1L).build()));

        var result = internshipService.findAll(null);

        assertThat(result).hasSize(1);
    }

    @Test
    void findAllWithSearchSearchesTitle() {
        when(internshipRepository.findByTitleContainingIgnoreCase("backend"))
                .thenReturn(List.of(Internship.builder().title("Backend Internship").build()));

        var result = internshipService.findAll("backend");

        assertThat(result).hasSize(1);
    }

    @Test
    void createBuildsInternshipWithCompanyAndTechnologies() {
        Company company = Company.builder().id(1L).name("Lanaco").build();
        Technology java = Technology.builder().id(2L).name("Java").build();

        when(companyService.getById(1L)).thenReturn(company);
        when(technologyService.getById(2L)).thenReturn(java);
        when(internshipRepository.save(any(Internship.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Internship result = internshipService.create(
                1L,
                " Backend ",
                " Description ",
                " Conditions ",
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 8, 1),
                Set.of(2L)
        );

        assertThat(result.getCompany()).isEqualTo(company);
        assertThat(result.getTitle()).isEqualTo("Backend");
        assertThat(result.getDescription()).isEqualTo("Description");
        assertThat(result.getTechnologies()).containsExactly(java);
        assertThat(result.isActive()).isTrue();
        assertThat(result.getCreatedAt()).isNotNull();
    }

    @Test
    void updateChangesFieldsAndTechnologies() {
        Internship internship = Internship.builder()
                .id(1L)
                .title("Old")
                .description("Old desc")
                .active(true)
                .build();

        Technology spring = Technology.builder().id(3L).name("Spring").build();

        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));
        when(technologyService.getById(3L)).thenReturn(spring);
        when(internshipRepository.save(any(Internship.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Internship result = internshipService.update(
                1L,
                "New",
                "New desc",
                null,
                null,
                null,
                Set.of(3L)
        );

        assertThat(result.getTitle()).isEqualTo("New");
        assertThat(result.getDescription()).isEqualTo("New desc");
        assertThat(result.getTechnologies()).containsExactly(spring);
    }

    @Test
    void deactivateSetsActiveFalse() {
        Internship internship = Internship.builder().id(1L).active(true).build();

        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));
        when(internshipRepository.save(any(Internship.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Internship result = internshipService.deactivate(1L);

        assertThat(result.isActive()).isFalse();
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(internshipRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> internshipService.getById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findAvailableFiltersActiveInternshipsByCompanyTechnologyAndSearch() {
        Company lanaco = Company.builder().id(1L).name("Lanaco").build();
        Technology java = Technology.builder().id(2L).name("Java").build();
        Internship matching = Internship.builder().id(3L).company(lanaco).title("Backend").technologies(Set.of(java)).build();
        Internship nonMatching = Internship.builder().id(4L).company(lanaco).title("Frontend").technologies(Set.of()).build();
        when(internshipRepository.findByActive(true)).thenReturn(List.of(matching, nonMatching));

        var result = internshipService.findAvailable("java", 1L, 2L);

        assertThat(result).containsExactly(matching);
    }
}
