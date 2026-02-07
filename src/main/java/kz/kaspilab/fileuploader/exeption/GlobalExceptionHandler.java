package kz.kaspilab.fileuploader.exeption;

import kz.kaspilab.fileuploader.model.dto.FileUploadResponse;
import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Глобальный обработчик исключений
 * Превращает любые ошибки в понятный JSON-ответ
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обрабатываем нашу бизнес-ошибку загрузки
     */
    @ExceptionHandler(FileUploadException.class)
    public ResponseEntity<FileUploadResponse> handleFileUploadException(FileUploadException ex) {
        return ResponseEntity
                .badRequest()
                .body(FileUploadResponse.failed(ex.getMessage()));
    }

    /**
     * Файл слишком большой (превышен лимит в application.yml)
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<FileUploadResponse> handleMaxSizeException(MaxUploadSizeExceededException ex) {
        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(FileUploadResponse.failed("Файл слишком большой. Максимальный размер: 50MB"));
    }

    /**
     * Все остальные неожиданные ошибки
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<FileUploadResponse> handleGenericException(Exception ex) {
        // В продакшене здесь лучше логировать ex в Sentry/ELK
        return ResponseEntity
                .internalServerError()
                .body(FileUploadResponse.failed("Внутренняя ошибка сервера. Попробуйте позже."));
    }
}