package com.example.backend.controllers;

import com.example.backend.dtos.TechnologyDtos.CreateTechnologyRequest;
import com.example.backend.dtos.TechnologyDtos.UpdateTechnologyRequest;
import com.example.backend.entities.Technology;
import com.example.backend.services.TechnologyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/technologies")
@RequiredArgsConstructor
public class TechnologyController {

    private final TechnologyService technologyService;

    @GetMapping
    public List<Technology> findAll(@RequestParam(required = false) String search) {
        return technologyService.findAll(search);
    }

    @GetMapping("/{id}")
    public Technology getById(@PathVariable Long id) {
        return technologyService.getById(id);
    }

    @PostMapping
    public Technology create(@Valid @RequestBody CreateTechnologyRequest request) {
        return technologyService.create(request.name());
    }

    @PutMapping("/{id}")
    public Technology update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTechnologyRequest request
    ) {
        return technologyService.update(id, request.name());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        technologyService.delete(id);
    }
}