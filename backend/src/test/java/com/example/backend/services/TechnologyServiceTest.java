package com.example.backend.services;

import com.example.backend.entities.Technology;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.TechnologyRepository;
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
class TechnologyServiceTest {

    @Mock
    private TechnologyRepository technologyRepository;

    @InjectMocks
    private TechnologyService technologyService;

    @Test
    void findAllWithoutSearchReturnsAll() {
        when(technologyRepository.findAll()).thenReturn(List.of(
                Technology.builder().id(1L).name("Java").build()
        ));

        var result = technologyService.findAll(null);

        assertThat(result).hasSize(1);
        verify(technologyRepository).findAll();
    }

    @Test
    void findAllWithSearchSearchesByName() {
        when(technologyRepository.findByNameContainingIgnoreCase("java"))
                .thenReturn(List.of(Technology.builder().id(1L).name("Java").build()));

        var result = technologyService.findAll("java");

        assertThat(result).hasSize(1);
        verify(technologyRepository).findByNameContainingIgnoreCase("java");
    }

    @Test
    void createRejectsDuplicateName() {
        when(technologyRepository.existsByNameIgnoreCase("Java")).thenReturn(true);

        assertThatThrownBy(() -> technologyService.create("Java"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(technologyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> technologyService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}