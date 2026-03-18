package org.example.crop_d.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileUploadServiceTest {

    private FileUploadService fileUploadService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileUploadService = new FileUploadService();
        ReflectionTestUtils.setField(fileUploadService, "uploadDir", tempDir.toString());
    }

    @Test
    void testUploadClaimDocument_Success() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "dummy content".getBytes());

        String path = fileUploadService.uploadClaimDocument(file, 1L);

        assertThat(path).isNotEmpty();
        assertThat(path).contains("claims/");
        assertThat(path).endsWith(".jpg");
        
        Path fullPath = fileUploadService.getFilePath(path);
        assertThat(Files.exists(fullPath)).isTrue();
    }

    @Test
    void testUploadClaimDocument_EmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", new byte[0]);

        assertThrows(IllegalArgumentException.class, () -> fileUploadService.uploadClaimDocument(file, 1L));
    }

    @Test
    void testUploadClaimDocument_InvalidExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "dummy".getBytes());

        assertThrows(IllegalArgumentException.class, () -> fileUploadService.uploadClaimDocument(file, 1L));
    }

    @Test
    void testDeleteFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "dummy".getBytes());
        String path = fileUploadService.uploadClaimDocument(file, 1L);

        boolean deleted = fileUploadService.deleteFile(path);

        assertThat(deleted).isTrue();
        assertThat(Files.exists(fileUploadService.getFilePath(path))).isFalse();
    }
}
