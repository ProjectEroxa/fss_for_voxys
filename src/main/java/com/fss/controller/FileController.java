package com.fss.controller;

import com.fss.dto.FileDeleteResponse;
import com.fss.dto.FileMetadataResponse;
import com.fss.dto.FileUploadResponse;
import com.fss.model.FileMetadata;
import com.fss.repository.FileMetadataRepository;
import com.fss.service.FileStorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "${app.cors.allowed-origins:*}")
public class FileController {
    //Идеально использовать только сервисный слой, но для примера оставил репозиторий
    private final FileMetadataRepository metadataRepository;
    private final FileStorageService fileStorageService;

    public FileController(FileMetadataRepository metadataRepository,
                          FileStorageService fileStorageService) {
        this.metadataRepository = metadataRepository;
        this.fileStorageService = fileStorageService;
    }

    /**
     * GET /api/files - получение всех файлов
     * @return список метаданных всех файлов
     */
    @GetMapping
    public ResponseEntity<List<FileMetadataResponse>> getAllFiles() {
        List<FileMetadata> metadataList = metadataRepository.findAll();

        // Преобразуем Entity в DTO
        List<FileMetadataResponse> response = metadataList.stream()
                .map(FileMetadataResponse::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/files/upload - загрузка файлов
     * @param files массив файлов для загрузки
     * @return информация о загруженных файлах и ошибках
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> uploadFiles(
            @RequestParam("files") MultipartFile[] files) {

        FileUploadResponse response = new FileUploadResponse();
        List<FileMetadataResponse> uploadedFiles = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                FileMetadata saved = fileStorageService.storeFile(file);
                uploadedFiles.add(FileMetadataResponse.fromEntity(saved));
            } catch (IOException e) {
                String errorMsg = String.format("Ошибка при сохранении файла '%s': %s",
                        file.getOriginalFilename(), e.getMessage());
                errors.add(errorMsg);
            }
        }

        response.setUploadedFiles(uploadedFiles);
        response.setErrors(errors);

        if (!errors.isEmpty()) {
            response.setMessage(String.format("Загружено: %d, ошибок: %d",
                    uploadedFiles.size(), errors.size()));
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(response);
        }

        response.setMessage("Все файлы успешно загружены");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/files/download/{id} - скачивание файла
     * @param id идентификатор файла
     * @return файл для скачивания
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) {
        // Поиск в БД
        FileMetadata metadata = metadataRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Файл с ID " + id + " не найден"));

        // Проверка на диске
        if (!fileStorageService.fileExists(metadata.getStoredFileName())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Файл не найден на диске");
        }

        try {
            Path filePath = fileStorageService.getFilePath(metadata.getStoredFileName());
            byte[] fileContent = Files.readAllBytes(filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(metadata.getMimeType()));
            headers.setContentDispositionFormData("attachment", metadata.getOriginalFileName());
            headers.setContentLength(metadata.getFileSize());

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileContent);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка при чтении файла");
        }
    }

    /**
     * DELETE /api/files - удаление файлов
     * @param ids список идентификаторов файлов для удаления
     * @return информация об удаленных файлах и ошибках
     */
    @DeleteMapping
    public ResponseEntity<FileDeleteResponse> deleteFiles(@RequestBody List<Long> ids) {
        FileDeleteResponse response = new FileDeleteResponse();
        List<Long> deletedIds = new ArrayList<>();
        Map<Long, String> errors = new HashMap<>();

        for (Long id : ids) {
            try {
                FileMetadata metadata = metadataRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Запись не найдена"));

                boolean deleted = fileStorageService.deleteFile(metadata.getStoredFileName());

                if (deleted) {
                    metadataRepository.deleteById(id);
                    deletedIds.add(id);
                } else {
                    errors.put(id, "Файл не найден на диске");
                }

            } catch (Exception e) {
                errors.put(id, e.getMessage());
            }
        }

        response.setDeletedIds(deletedIds);
        response.setErrors(errors);
        response.setMessage(String.format("Удалено: %d, ошибок: %d",
                deletedIds.size(), errors.size()));

        HttpStatus status = errors.isEmpty() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;
        return ResponseEntity.status(status).body(response);
    }

    /**
     * GET /api/files/search - поиск файлов по имени
     * @param query поисковый запрос
     * @return список найденных файлов
     */
    @GetMapping("/search")
    public ResponseEntity<List<FileMetadataResponse>> searchFiles(
            @RequestParam("query") String query) {

        List<FileMetadata> files = metadataRepository
                .findByOriginalFileNameContainingIgnoreCase(query);

        List<FileMetadataResponse> response = files.stream()
                .map(FileMetadataResponse::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/files/{id} - получение информации о конкретном файле
     * @param id идентификатор файла
     * @return метаданные файла
     */
    @GetMapping("/{id}")
    public ResponseEntity<FileMetadataResponse> getFileById(@PathVariable Long id) {
        FileMetadata metadata = metadataRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Файл с ID " + id + " не найден"));

        return ResponseEntity.ok(FileMetadataResponse.fromEntity(metadata));
    }
}