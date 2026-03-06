package com.fss.dto;

import java.time.LocalDateTime;

/**
 * DTO для отправки метаданных файла клиенту
 * Не содержит sensitive данных и служебных полей
 */
public class FileMetadataResponse {

    private Long id;
    private String fileName;        // originalFileName для клиента
    private Long fileSize;
    private LocalDateTime uploadDate;
    private String mimeType;

    // Конструктор по умолчанию
    public FileMetadataResponse() {
    }

    // Конструктор со всеми полями
    public FileMetadataResponse(Long id, String fileName, Long fileSize,
                                LocalDateTime uploadDate, String mimeType) {
        this.id = id;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.uploadDate = uploadDate;
        this.mimeType = mimeType;
    }

    // Фабричный метод для создания из Entity
    public static FileMetadataResponse fromEntity(com.fss.model.FileMetadata entity) {
        return new FileMetadataResponse(
                entity.getId(),
                entity.getOriginalFileName(),
                entity.getFileSize(),
                entity.getUploadDate(),
                entity.getMimeType()
        );
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public LocalDateTime getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(LocalDateTime uploadDate) {
        this.uploadDate = uploadDate;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    @Override
    public String toString() {
        return "FileMetadataResponse{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", uploadDate=" + uploadDate +
                ", mimeType='" + mimeType + '\'' +
                '}';
    }
}