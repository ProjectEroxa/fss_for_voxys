// Состояние приложения
let selectedFiles = new Set();

// Загрузка при старте
document.addEventListener('DOMContentLoaded', () => {
    refreshList();
    setupEventListeners();
});

// Настройка обработчиков
function setupEventListeners() {
    const searchInput = document.getElementById('searchInput');
    if (searchInput) {
        searchInput.addEventListener('input', debounce(searchFiles, 300));
    }
}

// Debounce функция
function debounce(func, delay) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, delay);
    };
}

// Поиск файлов
async function searchFiles() {
    const query = document.getElementById('searchInput').value.trim();

    if (query.length < 2) {
        refreshList();
        return;
    }

    try {
        const response = await fetch(`/api/files/search?query=${encodeURIComponent(query)}`);
        if (!response.ok) throw new Error('Ошибка поиска');
        const files = await response.json();
        displayFiles(files);
    } catch (error) {
        showStatus('error', 'Ошибка при поиске: ' + error.message);
    }
}

// Обновление списка
async function refreshList() {
    const filesList = document.getElementById('filesList');
    filesList.innerHTML = '<div class="loading">Загрузка...</div>';
    selectedFiles.clear();
    updateDeleteButton();

    try {
        const response = await fetch('/api/files');
        if (!response.ok) throw new Error('Ошибка загрузки');
        const files = await response.json();
        displayFiles(files);
    } catch (error) {
        filesList.innerHTML = `<div class="error">Ошибка: ${error.message}</div>`;
    }
}

// Отображение файлов
function displayFiles(files) {
    const filesList = document.getElementById('filesList');

    if (files.length === 0) {
        filesList.innerHTML = '<div class="empty">📭 Нет загруженных файлов</div>';
        return;
    }

    let html = '';
    files.forEach(file => {
        const size = formatFileSize(file.fileSize);
        const date = new Date(file.uploadDate).toLocaleString('ru-RU');
        const icon = getFileIcon(file.mimeType);

        html += `
            <div class="file-item" data-id="${file.id}">
                <input type="checkbox" class="file-checkbox" value="${file.id}"
                       onchange="toggleFileSelection(${file.id})"
                       ${selectedFiles.has(file.id) ? 'checked' : ''}>
                <div class="file-info">
                    <span class="file-name">${icon} ${escapeHtml(file.fileName)}</span>
                    <span class="file-meta">📅 ${date}</span>
                </div>
                <span class="file-size">${size}</span>
                <button onclick="downloadFile(${file.id})" class="download-btn">⬇️ Скачать</button>
            </div>
        `;
    });

    filesList.innerHTML = html;
}

// Иконка для типа файла
function getFileIcon(mimeType) {
    if (!mimeType) return '📁';
    if (mimeType.startsWith('image/')) return '🖼️';
    if (mimeType.startsWith('video/')) return '🎬';
    if (mimeType.startsWith('audio/')) return '🎵';
    if (mimeType.includes('pdf')) return '📄';
    if (mimeType.includes('word')) return '📝';
    if (mimeType.includes('excel')) return '📊';
    if (mimeType.includes('zip') || mimeType.includes('rar')) return '🗜️';
    return '📁';
}

// Экранирование HTML
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Форматирование размера
function formatFileSize(bytes) {
    if (bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

// Переключение выбора файла
function toggleFileSelection(id) {
    if (selectedFiles.has(id)) {
        selectedFiles.delete(id);
    } else {
        selectedFiles.add(id);
    }
    updateDeleteButton();
}

// Обновление кнопки удаления
function updateDeleteButton() {
    const deleteBtn = document.getElementById('deleteSelectedBtn');
    if (deleteBtn) {
        const count = selectedFiles.size;
        deleteBtn.textContent = count > 0
            ? `🗑️ Удалить выбранные (${count})`
            : '🗑️ Удалить выбранные';
        deleteBtn.disabled = count === 0;
    }
}

// Выбрать все
function selectAll() {
    const selectAllCheckbox = document.getElementById('selectAllCheckbox');
    const checkboxes = document.querySelectorAll('.file-checkbox');

    checkboxes.forEach(cb => {
        cb.checked = selectAllCheckbox.checked;
        const id = parseInt(cb.value);
        if (selectAllCheckbox.checked) {
            selectedFiles.add(id);
        } else {
            selectedFiles.delete(id);
        }
    });

    updateDeleteButton();
}

// Загрузка файлов
async function uploadFiles() {
    const fileInput = document.getElementById('fileInput');
    const status = document.getElementById('uploadStatus');

    if (fileInput.files.length === 0) {
        showStatus('error', 'Выберите файлы для загрузки');
        return;
    }

    const formData = new FormData();
    for (let file of fileInput.files) {
        formData.append('files', file);
    }

    showStatus('loading', 'Загрузка...');

    try {
        const response = await fetch('/api/files/upload', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) throw new Error('Ошибка загрузки');

        const result = await response.json();
        showStatus('success', `✅ Загружено файлов: ${result.uploadedFiles?.length || 0}`);
        fileInput.value = '';
        await refreshList();

        setTimeout(() => {
            document.getElementById('uploadStatus').innerHTML = '';
        }, 3000);

    } catch (error) {
        showStatus('error', '❌ Ошибка: ' + error.message);
    }
}

// Скачивание файла
async function downloadFile(id) {
    try {
        const response = await fetch(`/api/files/download/${id}`);
        if (!response.ok) throw new Error('Ошибка скачивания');

        const blob = await response.blob();
        const contentDisposition = response.headers.get('Content-Disposition');
        let filename = 'file';

        if (contentDisposition) {
            const match = contentDisposition.match(/filename="?(.+)"?/);
            if (match) filename = match[1];
        }

        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = filename;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        window.URL.revokeObjectURL(url);

    } catch (error) {
        alert('Ошибка при скачивании: ' + error.message);
    }
}

// Удаление выбранных файлов
async function deleteSelected() {
    if (selectedFiles.size === 0) {
        alert('Выберите файлы для удаления');
        return;
    }

    if (!confirm(`Удалить ${selectedFiles.size} файл(ов)?`)) {
        return;
    }

    const ids = Array.from(selectedFiles);

    try {
        const response = await fetch('/api/files', {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(ids)
        });

        if (!response.ok) throw new Error('Ошибка удаления');

        const result = await response.json();
        showStatus('success', result.message || 'Файлы удалены');

        selectedFiles.clear();
        document.getElementById('selectAllCheckbox').checked = false;
        updateDeleteButton();
        await refreshList();

    } catch (error) {
        showStatus('error', 'Ошибка: ' + error.message);
    }
}

// Показ статуса
function showStatus(type, message) {
    const status = document.getElementById('uploadStatus');
    status.className = 'status ' + type;
    status.innerHTML = message;
}