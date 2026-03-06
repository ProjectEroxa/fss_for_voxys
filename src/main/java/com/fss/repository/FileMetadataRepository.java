package com.fss.repository;

import com.fss.model.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {

    // Поиск по оригинальному имени
    List<FileMetadata> findByOriginalFileNameContainingIgnoreCase(String fileName);

    // Проверка существования файла по storedFileName
    boolean existsByStoredFileName(String storedFileName);

    // Массовое удаление (batch delete)
    @Modifying
    @Transactional
    @Query("DELETE FROM FileMetadata f WHERE f.id IN :ids")
    void deleteAllByIdIn(@Param("ids") List<Long> ids);
}