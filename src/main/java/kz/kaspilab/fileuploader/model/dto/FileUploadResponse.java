package kz.kaspilab.fileuploader.model.dto;

public record FileUploadResponse(
        String idempotencyKey,
        String status,
        String message
) {
    public static FileUploadResponse accepted(String key) {
        return new FileUploadResponse(key, "ACCEPTED", "File accepted for processing");
    }

    public static FileUploadResponse alreadyProcessed(String key) {
        return new FileUploadResponse(key, "ALREADY_PROCESSED", "File already uploaded");
    }

    public static FileUploadResponse failed(String message) {
        return new FileUploadResponse(null, "FAILED", message);
    }
}
