package com.example.backend.services;

import com.example.backend.entities.Company;
import com.example.backend.entities.User;
import com.example.backend.enums.UserRole;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private CompanyService companyService;

    @Test
    void findAllWithoutSearchReturnsAll() {
        when(companyRepository.findAll()).thenReturn(List.of(Company.builder().id(1L).build()));

        var result = companyService.findAll(null);

        assertThat(result).hasSize(1);
    }

    @Test
    void findAllWithSearchSearchesName() {
        when(companyRepository.findByNameContainingIgnoreCase("lana"))
                .thenReturn(List.of(Company.builder().id(1L).name("Lanaco").build()));

        var result = companyService.findAll("lana");

        assertThat(result).hasSize(1);
    }

    @Test
    void createCreatesUserAndCompany() {
        User user = User.builder().id(1L).role(UserRole.COMPANY).build();

        when(userService.create("c@test.com", "hash", UserRole.COMPANY)).thenReturn(user);
        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Company result = companyService.create("c@test.com", "hash", " Lanaco ");

        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getName()).isEqualTo("Lanaco");
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void updateChangesName() {
        Company company = Company.builder().id(1L).name("Old").build();

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Company result = companyService.update(1L, "New");

        assertThat(result.getName()).isEqualTo("New");
    }

    @Test
    void setActiveUpdatesCompanyAndUser() {
        User user = User.builder().id(10L).build();
        Company company = Company.builder().id(1L).user(user).active(true).build();

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Company result = companyService.setActive(1L, false);

        assertThat(result.isActive()).isFalse();
        verify(userService).setActive(10L, false);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(companyRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companyService.getById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}