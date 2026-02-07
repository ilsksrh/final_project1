package kz.kaspilab.fileuploader.model.dto;

import org.springframework.web.multipart.MultipartFile;

public record FileUploadRequest(
        MultipartFile file,
        String clientId,
        String idempotencyKey
) {}
