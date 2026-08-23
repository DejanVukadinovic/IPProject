package com.example.backend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_cvs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentCv {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "europass_json", nullable = false, columnDefinition = "TEXT")
    private String europassJson;

    @Column(name = "ai_text_snapshot", nullable = false, columnDefinition = "TEXT")
    private String aiTextSnapshot;

    @Column(name = "pdf_object_key", nullable = false, columnDefinition = "TEXT")
    private String pdfObjectKey;

    @Column(name = "profile_image_object_key", columnDefinition = "TEXT")
    private String profileImageObjectKey;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
