package com.fss.dto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DTO для ответа при удалении файлов
 */
public class FileDeleteResponse {

    private List<Long> deletedIds;
    private Map<Long, String> errors = new HashMap<>();
    private String message;
    private int successCount;
    private int errorCount;

    public FileDeleteResponse() {
    }

    public FileDeleteResponse(List<Long> deletedIds, Map<Long, String> errors, String message) {
        this.deletedIds = deletedIds;
        this.errors = errors != null ? errors : new HashMap<>();
        this.message = message;
        this.successCount = deletedIds != null ? deletedIds.size() : 0;
        this.errorCount = this.errors.size();
    }

    // Геттеры и сеттеры
    public List<Long> getDeletedIds() {
        return deletedIds;
    }

    public void setDeletedIds(List<Long> deletedIds) {
        this.deletedIds = deletedIds;
        this.successCount = deletedIds != null ? deletedIds.size() : 0;
    }

    public Map<Long, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<Long, String> errors) {
        this.errors = errors != null ? errors : new HashMap<>();
        this.errorCount = this.errors.size();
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

    // Добавление ошибки для конкретного ID
    public void addError(Long id, String errorMessage) {
        this.errors.put(id, errorMessage);
        this.errorCount = this.errors.size();
    }

    @Override
    public String toString() {
        return "FileDeleteResponse{" +
                "successCount=" + successCount +
                ", errorCount=" + errorCount +
                ", message='" + message + '\'' +
                '}';
    }
}