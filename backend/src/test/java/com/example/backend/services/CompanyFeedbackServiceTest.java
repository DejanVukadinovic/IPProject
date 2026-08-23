package com.example.backend.services;

import com.example.backend.entities.Application;
import com.example.backend.entities.CompanyFeedback;
import com.example.backend.enums.ApplicationStatus;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.repositories.CompanyFeedbackRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyFeedbackServiceTest {

    @Mock
    private CompanyFeedbackRepository companyFeedbackRepository;

    @Mock
    private ApplicationService applicationService;

    @InjectMocks
    private CompanyFeedbackService companyFeedbackService;

    @Test
    void createSavesTrimmedFeedbackForAcceptedApplication() {
        Application application = Application.builder().id(4L).status(ApplicationStatus.ACCEPTED).build();
        when(applicationService.getById(4L)).thenReturn(application);
        when(companyFeedbackRepository.save(any(CompanyFeedback.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CompanyFeedback result = companyFeedbackService.create(4L, "  Excellent progress.  ");

        assertThat(result.getApplication()).isEqualTo(application);
        assertThat(result.getComment()).isEqualTo("Excellent progress.");
        assertThat(result.getCreatedAt()).isNotNull();
    }

    @Test
    void createRejectsFeedbackForNonAcceptedApplication() {
        when(applicationService.getById(4L)).thenReturn(
                Application.builder().id(4L).status(ApplicationStatus.PENDING).build()
        );

        assertThatThrownBy(() -> companyFeedbackService.create(4L, "Feedback"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Feedback can only be added for accepted applications");
    }

    @Test
    void getByIdThrowsWhenFeedbackIsMissing() {
        when(companyFeedbackRepository.findById(4L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companyFeedbackService.getById(4L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
