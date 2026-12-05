package com.smarthire.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.springframework.core.io.Resource;
import org.springframework.core.io.PathResource;
import com.smarthire.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeStorageService {
	private static final Logger logger =
	        LoggerFactory.getLogger(ResumeStorageService.class);

    private final Path storageLocation;

    public ResumeStorageService(
            @Value("${app.upload.dir}") String uploadDir) {

        this.storageLocation = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(this.storageLocation);
        } catch (IOException ex) {
            throw new RuntimeException(
                    "Could not create resume storage directory", ex);
        }
    }

    public String storeFile(MultipartFile file) throws IOException {

        validateFile(file);

        String originalFilename = file.getOriginalFilename();

        String extension = originalFilename.substring(
                originalFilename.lastIndexOf(".")).toLowerCase();

        if (!extension.equals(".pdf") && !extension.equals(".docx")) {
            throw new IllegalArgumentException("Invalid resume extension");
        }
        if (!hasValidSignature(file, extension)) {
            throw new IllegalArgumentException(
                    "File content does not match the selected file type");
        }
        if (extension.equals(".docx") && !isValidDocx(file)) {
            throw new IllegalArgumentException(
                    "Invalid DOCX resume file");
        }

        String filename = UUID.randomUUID() + extension;

        Path targetLocation = storageLocation.resolve(filename);

        try (InputStream input = file.getInputStream()) {
            Files.copy(input, targetLocation);
        }
        logger.info("Resume uploaded successfully. Filename: {}", filename);

        return filename;
    }
    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Resume file cannot be empty");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Resume file size cannot exceed 5 MB");
        }

        String filename = file.getOriginalFilename();

        if (filename == null ||
                !(filename.toLowerCase().endsWith(".pdf")
                || filename.toLowerCase().endsWith(".docx"))) {

            throw new IllegalArgumentException(
                    "Only PDF and DOCX files are allowed");
        }

        String contentType = file.getContentType();

        if (!MediaType.APPLICATION_PDF_VALUE.equals(contentType)
                && !"application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                        .equals(contentType)) {

            throw new IllegalArgumentException(
                    "Invalid resume file content type");
        }
    }
    private boolean hasValidSignature(MultipartFile file, String extension)
            throws IOException {

        try (InputStream input = file.getInputStream()) {

            byte[] header = input.readNBytes(4);

            if (extension.equals(".pdf")) {
                return header.length == 4
                        && header[0] == '%'
                        && header[1] == 'P'
                        && header[2] == 'D'
                        && header[3] == 'F';
            }

            if (extension.equals(".docx")) {
                return header.length == 4
                        && header[0] == 'P'
                        && header[1] == 'K'
                        && header[2] == 3
                        && header[3] == 4;
            }

            return false;
        }
    }
    private boolean isValidDocx(MultipartFile file) throws IOException {

        Set<String> requiredEntries = new HashSet<>();

        try (ZipInputStream zip = new ZipInputStream(file.getInputStream())) {

            ZipEntry entry;

            while ((entry = zip.getNextEntry()) != null) {
                requiredEntries.add(entry.getName());
                zip.closeEntry();
            }
        }

        return requiredEntries.contains("[Content_Types].xml")
                && requiredEntries.contains("word/document.xml");
    }
    public Resource loadFileAsResource(String filename) {

        if (filename == null || filename.isBlank()) {
            throw new ResourceNotFoundException("Resume not found");
        }

        Path filePath = storageLocation.resolve(filename).normalize();

        if (!filePath.startsWith(storageLocation)) {
            throw new IllegalArgumentException("Invalid resume file path");
        }

        Resource resource = new PathResource(filePath);

        if (!resource.exists() || !resource.isReadable()) {
            throw new ResourceNotFoundException("Resume file not found");
        }

        return resource;
    }
    public void deleteFile(String filename) throws IOException {

        if (filename == null || filename.isBlank()) {
            return;
        }

        Path filePath = storageLocation.resolve(filename).normalize();

        if (!filePath.startsWith(storageLocation)) {
            throw new IllegalArgumentException("Invalid resume file path");
        }

        boolean deleted = Files.deleteIfExists(filePath);

        if (deleted) {
            logger.info("Resume deleted successfully. Filename: {}", filename);
        }
    }
}