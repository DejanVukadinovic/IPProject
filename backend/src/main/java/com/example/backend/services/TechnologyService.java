package com.example.backend.services;

import com.example.backend.entities.Technology;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.TechnologyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TechnologyService {

    private final TechnologyRepository technologyRepository;

    public List<Technology> findAll(String search) {
        if (search == null || search.isBlank()) {
            return technologyRepository.findAll();
        }
        return technologyRepository.findByNameContainingIgnoreCase(search);
    }

    public Technology getById(Long id) {
        return technologyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Technology not found"));
    }

    public Technology create(String name) {
        if (technologyRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Technology already exists");
        }

        return technologyRepository.save(
                Technology.builder()
                        .name(name.trim())
                        .build()
        );
    }

    public Technology update(Long id, String name) {
        Technology technology = getById(id);
        technology.setName(name.trim());
        return technologyRepository.save(technology);
    }

    public void delete(Long id) {
        if (!technologyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Technology not found");
        }
        technologyRepository.deleteById(id);
    }
}