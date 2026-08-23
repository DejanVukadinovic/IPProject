package com.example.backend.services;

import com.example.backend.entities.Company;
import com.example.backend.entities.User;
import com.example.backend.enums.UserRole;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserService userService;

    public List<Company> findAll(String search) {
        if (search == null || search.isBlank()) {
            return companyRepository.findAll();
        }
        return companyRepository.findByNameContainingIgnoreCase(search);
    }

    public Company getById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
    }

    public Company getByUserId(Long userId) {
        return companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
    }

    public Company create(String email, String passwordHash, String name) {
        User user = userService.create(email, passwordHash, UserRole.COMPANY);

        return companyRepository.save(Company.builder()
                .user(user)
                .name(name.trim())
                .active(true)
                .build());
    }

    public Company update(Long id, String name) {
        Company company = getById(id);
        company.setName(name.trim());
        return companyRepository.save(company);
    }

    public Company setActive(Long id, boolean active) {
        Company company = getById(id);
        company.setActive(active);
        userService.setActive(company.getUser().getId(), active);
        return companyRepository.save(company);
    }
}