package com.fss.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO для ответа при загрузке нескольких файлов
 */
public class FileUploadResponse {

    private List<FileMetadataResponse> uploadedFiles = new ArrayList<>();
    private List<String> errors = new ArrayList<>();
    private String message;
    private int successCount;
    private int errorCount;

    public FileUploadResponse() {
    }

    public FileUploadResponse(List<FileMetadataResponse> uploadedFiles,
                              List<String> errors, String message) {
        this.uploadedFiles = uploadedFiles;
        this.errors = errors;
        this.message = message;
        this.successCount = uploadedFiles != null ? uploadedFiles.size() : 0;
        this.errorCount = errors != null ? errors.size() : 0;
    }

    // Геттеры и сеттеры
    public List<FileMetadataResponse> getUploadedFiles() {
        return uploadedFiles;
    }

    public void setUploadedFiles(List<FileMetadataResponse> uploadedFiles) {
        this.uploadedFiles = uploadedFiles;
        this.successCount = uploadedFiles != null ? uploadedFiles.size() : 0;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
        this.errorCount = errors != null ? errors.size() : 0;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getErrorCount() {
        return errorCount;
    }

    // Метод для добавления одного успешного файла
    public void addUploadedFile(FileMetadataResponse file) {
        if (this.uploadedFiles == null) {
            this.uploadedFiles = new ArrayList<>();
        }
        this.uploadedFiles.add(file);
        this.successCount = this.uploadedFiles.size();
    }

    // Метод для добавления одной ошибки
    public void addError(String error) {
        if (this.errors == null) {
            this.errors = new ArrayList<>();
        }
        this.errors.add(error);
        this.errorCount = this.errors.size();
    }

    @Override
    public String toString() {
        return "FileUploadResponse{" +
                "successCount=" + successCount +
                ", errorCount=" + errorCount +
                ", message='" + message + '\'' +
                '}';
    }
}