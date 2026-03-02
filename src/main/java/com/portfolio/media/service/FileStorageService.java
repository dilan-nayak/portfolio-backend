package com.portfolio.media.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Stores uploaded files on local filesystem and returns public URL paths.
 */
@Service
public class FileStorageService {

    private static final Set<String> DOCUMENT_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    @Value("${portfolio.storage.documents-dir:./data/documents}")
    private String documentsDirectory;

    @Value("${portfolio.storage.max-document-bytes:12582912}")
    private long maxDocumentBytes;

    @Value("${portfolio.storage.images-dir:./data/images}")
    private String imagesDirectory;

    @Value("${portfolio.storage.max-image-bytes:10485760}")
    private long maxImageBytes;

    public String storeDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a resume file.");
        }
        if (file.getSize() > maxDocumentBytes) {
            throw new IllegalArgumentException("Resume file size must be 12 MB or smaller.");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String extension = getExtension(originalName);
        if (!DOCUMENT_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Only PDF, DOC, and DOCX files are allowed.");
        }
        String generatedFileName = store(file, documentsDirectory, extension);
        return "/api/files/documents/" + generatedFileName;
    }

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select an image file.");
        }
        if (file.getSize() > maxImageBytes) {
            throw new IllegalArgumentException("Image size must be 10 MB or smaller.");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String extension = getExtension(originalName);
        if (!IMAGE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Only JPG, JPEG, PNG, WEBP, and GIF files are allowed.");
        }

        String generatedFileName = store(file, imagesDirectory, extension);
        return "/api/files/images/" + generatedFileName;
    }

    public Path resolveDocument(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name is required.");
        }

        return resolvePath(fileName, documentsDirectory);
    }

    public Path resolveImage(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name is required.");
        }
        return resolvePath(fileName, imagesDirectory);
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }

    private String store(MultipartFile file, String directory, String extension) {
        Path storageDir = Paths.get(directory).toAbsolutePath().normalize();
        String generatedFileName = UUID.randomUUID() + "." + extension;
        Path targetPath = storageDir.resolve(generatedFileName);

        try {
            Files.createDirectories(storageDir);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return generatedFileName;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store uploaded file.", ex);
        }
    }

    private Path resolvePath(String fileName, String directory) {
        String cleanName = StringUtils.cleanPath(fileName);
        Path storageDir = Paths.get(directory).toAbsolutePath().normalize();
        Path resolved = storageDir.resolve(cleanName).normalize();
        if (!resolved.startsWith(storageDir)) {
            throw new IllegalArgumentException("Invalid file path.");
        }
        return resolved;
    }
}
