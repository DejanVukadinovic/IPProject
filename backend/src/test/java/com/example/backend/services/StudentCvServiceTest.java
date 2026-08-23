package com.example.backend.services;

import com.example.backend.entities.Student;
import com.example.backend.entities.StudentCv;
import com.example.backend.repositories.StudentCvRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentCvServiceTest {

    @Mock
    private StudentCvRepository studentCvRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private EuropassCvGeneratorService europassCvGeneratorService;

    @Mock
    private MinioStorageService minioStorageService;

    @InjectMocks
    private StudentCvService studentCvService;

    @Test
    void createNewCvDeactivatesPreviousActiveCv() {
        Student student = Student.builder().id(1L).build();
        StudentCv oldCv = StudentCv.builder().id(10L).student(student).active(true).build();

        when(studentService.getById(1L)).thenReturn(student);
        when(studentCvRepository.findByStudentIdAndActive(1L, true)).thenReturn(Optional.of(oldCv));
        when(studentCvRepository.save(any(StudentCv.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(europassCvGeneratorService.generatePdf("{\"SkillsPassport\":{}}"))
                .thenReturn("pdf".getBytes());
        when(minioStorageService.uploadCvPdf(1L, "pdf".getBytes())).thenReturn("cvs/student-1/cv-1.pdf");

        StudentCv result = studentCvService.createNewCv(
                1L,
                "{\"SkillsPassport\":{}}",
                "Java Spring React"
        );

        assertThat(oldCv.isActive()).isFalse();
        assertThat(result.isActive()).isTrue();
        assertThat(result.getPdfObjectKey()).isEqualTo("cvs/student-1/cv-1.pdf");

        verify(studentCvRepository, times(2)).save(any(StudentCv.class));
    }

    @Test
    void createNewCvWithPhotoStoresPhotoKey() {
        Student student = Student.builder().id(1L).build();
        MockMultipartFile photo = new MockMultipartFile("photo", "photo.png", "image/png", new byte[]{1, 2});
        when(studentService.getById(1L)).thenReturn(student);
        when(studentCvRepository.findByStudentIdAndActive(1L, true)).thenReturn(Optional.empty());
        when(europassCvGeneratorService.generatePdf("{}" )).thenReturn("pdf".getBytes());
        when(minioStorageService.uploadCvPdf(1L, "pdf".getBytes())).thenReturn("cv.pdf");
        when(minioStorageService.uploadCvPhoto(1L, new byte[]{1, 2}, "image/png")).thenReturn("photo.png");
        when(studentCvRepository.save(any(StudentCv.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentCv result = studentCvService.createNewCv(1L, "{}", "Java", photo);

        assertThat(result.getProfileImageObjectKey()).isEqualTo("photo.png");
    }

    @Test
    void createPdfDownloadUrlUsesStoredPdfKey() {
        StudentCv cv = StudentCv.builder().id(3L).pdfObjectKey("cv.pdf").build();
        when(studentCvRepository.findById(3L)).thenReturn(Optional.of(cv));
        when(minioStorageService.createCvPdfDownloadUrl("cv.pdf")).thenReturn("https://storage.example/cv.pdf?signature");

        assertThat(studentCvService.createPdfDownloadUrl(3L))
                .isEqualTo("https://storage.example/cv.pdf?signature");
    }
}
