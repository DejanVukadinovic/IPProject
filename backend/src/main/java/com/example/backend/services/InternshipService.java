package com.example.backend.services;

import com.example.backend.entities.Company;
import com.example.backend.entities.Internship;
import com.example.backend.entities.Technology;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.InternshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final CompanyService companyService;
    private final TechnologyService technologyService;

    public List<Internship> findAll(String search) {
        if (search == null || search.isBlank()) {
            return internshipRepository.findAll();
        }
        return internshipRepository.findByTitleContainingIgnoreCase(search);
    }

    public List<Internship> findAvailable(String search, Long companyId, Long technologyId) {
        return findActive().stream()
                .filter(internship -> matchesSearch(internship, search))
                .filter(internship -> companyId == null || internship.getCompany().getId().equals(companyId))
                .filter(internship -> technologyId == null || internship.getTechnologies().stream()
                        .anyMatch(technology -> technology.getId().equals(technologyId)))
                .toList();
    }

    public List<Internship> findActive() {
        return internshipRepository.findByActive(true);
    }

    public List<Internship> findByCompany(Long companyId) {
        return internshipRepository.findByCompanyId(companyId);
    }

    public List<Internship> findByTechnology(Long technologyId) {
        return internshipRepository.findByTechnologiesId(technologyId);
    }

    public Internship getById(Long id) {
        return internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found"));
    }

    public Internship create(
            Long companyId,
            String title,
            String description,
            String conditionsText,
            LocalDate startDate,
            LocalDate endDate,
            Set<Long> technologyIds
    ) {
        Company company = companyService.getById(companyId);

        return internshipRepository.save(Internship.builder()
                .company(company)
                .title(title.trim())
                .description(description.trim())
                .conditionsText(conditionsText)
                .startDate(startDate)
                .endDate(endDate)
                .active(true)
                .createdAt(LocalDateTime.now())
                .technologies(resolveTechnologies(technologyIds))
                .build());
    }

    public Internship update(
            Long id,
            String title,
            String description,
            String conditionsText,
            LocalDate startDate,
            LocalDate endDate,
            Set<Long> technologyIds
    ) {
        Internship internship = getById(id);

        internship.setTitle(title.trim());
        internship.setDescription(description.trim());
        internship.setConditionsText(conditionsText);
        internship.setStartDate(startDate);
        internship.setEndDate(endDate);
        internship.setTechnologies(resolveTechnologies(technologyIds));

        return internshipRepository.save(internship);
    }

    public Internship deactivate(Long id) {
        Internship internship = getById(id);
        internship.setActive(false);
        return internshipRepository.save(internship);
    }

    private Set<Technology> resolveTechnologies(Set<Long> technologyIds) {
        Set<Technology> technologies = new HashSet<>();

        if (technologyIds == null || technologyIds.isEmpty()) {
            return technologies;
        }

        for (Long technologyId : technologyIds) {
            technologies.add(technologyService.getById(technologyId));
        }

        return technologies;
    }

    public java.util.Optional<Internship> findNewestActiveInternship() {
        return internshipRepository.findTopByActiveTrueOrderByCreatedAtDesc();
    }

    private boolean matchesSearch(Internship internship, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String normalizedSearch = search.trim().toLowerCase();
        return internship.getTitle().toLowerCase().contains(normalizedSearch)
                || internship.getCompany().getName().toLowerCase().contains(normalizedSearch)
                || internship.getTechnologies().stream()
                .anyMatch(technology -> technology.getName().toLowerCase().contains(normalizedSearch));
    }
}
