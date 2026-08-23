package com.example.backend.services;

import com.example.backend.exceptions.ExternalServiceException;
import io.minio.MinioClient;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

@Service
@RequiredArgsConstructor
public class MinioStorageService {

    private final MinioClient minioClient;

    @Value("${minio.bucket.cv-pdfs}")
    private String cvBucket;

    @Value("${minio.cv-download-url-expiry-seconds:900}")
    private int cvDownloadUrlExpirySeconds;

    public String uploadCvPdf(Long studentId, byte[] pdfBytes) {
        String objectKey = "cvs/student-" + studentId + "/cv-" + System.currentTimeMillis() + ".pdf";

        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(cvBucket)
                            .object(objectKey)
                            .stream(new ByteArrayInputStream(pdfBytes), pdfBytes.length, -1)
                            .contentType("application/pdf")
                            .build()
            );

            return objectKey;
        } catch (Exception ex) {
            throw new ExternalServiceException("Failed to upload CV PDF to MinIO");
        }
    }

    public String uploadCvPhoto(Long studentId, byte[] photoBytes, String contentType) {
        String safeContentType = contentType == null || contentType.isBlank() ? "application/octet-stream" : contentType;
        String extension = safeContentType.equals("image/png") ? "png" : "jpg";
        String objectKey = "cvs/student-" + studentId + "/photo-" + System.currentTimeMillis() + "." + extension;

        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(cvBucket)
                            .object(objectKey)
                            .stream(new ByteArrayInputStream(photoBytes), photoBytes.length, -1)
                            .contentType(safeContentType)
                            .build()
            );
            return objectKey;
        } catch (Exception ex) {
            throw new ExternalServiceException("Failed to upload CV photo to MinIO");
        }
    }

    public String createCvPdfDownloadUrl(String objectKey) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(cvBucket)
                            .object(objectKey)
                            .expiry(cvDownloadUrlExpirySeconds)
                            .build()
            );
        } catch (Exception ex) {
            throw new ExternalServiceException("Failed to create CV PDF download URL");
        }
    }
}
