package com.example.backend.services;

import com.example.backend.dtos.CsvImportResult;
import com.example.backend.exceptions.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CsvImportServiceTest {

    @Mock
    private StudentService studentService;

    @Mock
    private UserService userService;

    @InjectMocks
    private CsvImportService csvImportService;

    @Test
    void importStudentsCreatesOnlyValidNewStudents() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "students.csv", "text/csv", ("email,password,firstName,lastName\n"
                + "ana@example.com,hash,Ana,Anic\n"
                + "existing@example.com,hash,Existing,Student\n"
                + "invalid@example.com,,Invalid,Student\n"
                + "too,few,columns\n"
                + "\n").getBytes()
        );
        when(userService.existsByEmail("ana@example.com")).thenReturn(false);
        when(userService.existsByEmail("existing@example.com")).thenReturn(true);

        CsvImportResult result = csvImportService.importStudents(file);

        assertThat(result.created()).isEqualTo(1);
        assertThat(result.skipped()).isEqualTo(4);
        verify(studentService).create("ana@example.com", "hash", "Ana", "Anic");
        verify(studentService, never()).create("existing@example.com", "hash", "Existing", "Student");
    }

    @Test
    void importStudentsRejectsMissingFile() {
        assertThatThrownBy(() -> csvImportService.importStudents(null))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("CSV file is required");
    }
}
