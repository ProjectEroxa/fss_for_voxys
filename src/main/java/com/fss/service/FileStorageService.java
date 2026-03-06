package com.fss.service;

import com.fss.model.FileMetadata;
import com.fss.repository.FileMetadataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    private final Path fileStorageLocation;
    private final FileMetadataRepository metadataRepository;

    public FileStorageService(
            @Value("${file.storage.location}") String storageLocation,
            FileMetadataRepository metadataRepository) {

        this.fileStorageLocation = Paths.get(storageLocation).toAbsolutePath().normalize();
        this.metadataRepository = metadataRepository;
        log.info("Директория для загрузок: {}", this.fileStorageLocation);
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(fileStorageLocation);
            log.info("Директория создана: {}", fileStorageLocation);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию для загрузок", e);
        }
    }

    public FileMetadata storeFile(MultipartFile file) throws IOException {
        String originalFileName = file.getOriginalFilename();
        String storedFileName = generateStoredFileName(originalFileName);

        Path targetLocation = fileStorageLocation.resolve(storedFileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        FileMetadata metadata = new FileMetadata(
                originalFileName != null ? originalFileName : "unknown",
                storedFileName,
                file.getSize(),
                file.getContentType() != null ? file.getContentType() : "application/octet-stream",
                LocalDateTime.now()
        );

        FileMetadata saved = metadataRepository.save(metadata);
        log.info("Файл сохранен: id={}, имя={}", saved.getId(), originalFileName);

        return saved;
    }

    private String generateStoredFileName(String originalFileName) {
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return UUID.randomUUID() + extension;
    }

    public Path getFilePath(String storedFileName) {
        return fileStorageLocation.resolve(storedFileName);
    }

    public boolean deleteFile(String storedFileName) {
        try {
            Path filePath = getFilePath(storedFileName);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("Ошибка при удалении файла: {}", storedFileName, e);
            return false;
        }
    }

    public boolean fileExists(String storedFileName) {
        return Files.exists(getFilePath(storedFileName));
    }
}