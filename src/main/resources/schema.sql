-- Создание таблицы для хранения метаданных файлов
CREATE TABLE IF NOT EXISTS file_metadata (
    id SERIAL PRIMARY KEY,
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL UNIQUE,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    upload_date TIMESTAMP NOT NULL
);

-- Индекс для поиска по дате загрузки
CREATE INDEX IF NOT EXISTS idx_upload_date ON file_metadata(upload_date);