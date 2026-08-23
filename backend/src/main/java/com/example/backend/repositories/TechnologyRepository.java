package com.example.backend.repositories;

import com.example.backend.entities.Technology;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TechnologyRepository extends JpaRepository<Technology, Long> {

    Optional<Technology> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<Technology> findByNameContainingIgnoreCase(String name);
}