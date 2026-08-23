package com.example.backend.services;

import com.example.backend.entities.Application;
import com.example.backend.entities.Student;
import com.example.backend.entities.WorkDiaryEntry;
import com.example.backend.enums.ApplicationStatus;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.WorkDiaryEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkDiaryEntryService {

    private final WorkDiaryEntryRepository workDiaryEntryRepository;
    private final StudentService studentService;
    private final ApplicationService applicationService;

    public WorkDiaryEntry getById(Long id) {
        return workDiaryEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diary entry not found"));
    }

    public List<WorkDiaryEntry> findByStudent(Long studentId) {
        return workDiaryEntryRepository.findByStudentIdOrderByWeekStartDateDesc(studentId);
    }

    public List<WorkDiaryEntry> findByApplication(Long applicationId) {
        return workDiaryEntryRepository.findByApplicationIdOrderByWeekStartDateDesc(applicationId);
    }

    public List<WorkDiaryEntry> findByCompany(Long companyId) {
        return workDiaryEntryRepository.findByApplicationInternshipCompanyIdOrderByWeekStartDateDesc(companyId);
    }

    public WorkDiaryEntry create(
            Long studentId,
            Long applicationId,
            LocalDate weekStartDate,
            String activities
    ) {
        Student student = studentService.getById(studentId);
        Application application = null;

        if (applicationId != null) {
            application = applicationService.getById(applicationId);

            if (!application.getStudent().getId().equals(studentId)) {
                throw new IllegalArgumentException("Application does not belong to student");
            }

            if (application.getStatus() != ApplicationStatus.ACCEPTED) {
                throw new IllegalArgumentException("Diary can only be created for accepted applications");
            }
        }

        return workDiaryEntryRepository.save(WorkDiaryEntry.builder()
                .student(student)
                .application(application)
                .weekStartDate(weekStartDate)
                .activities(activities.trim())
                .createdAt(LocalDateTime.now())
                .build());
    }

    public WorkDiaryEntry update(Long id, LocalDate weekStartDate, String activities) {
        WorkDiaryEntry entry = getById(id);
        entry.setWeekStartDate(weekStartDate);
        entry.setActivities(activities.trim());
        return workDiaryEntryRepository.save(entry);
    }

    public void delete(Long id) {
        workDiaryEntryRepository.delete(getById(id));
    }
}
