package kz.kaspilab.fileuploader.service.async;

import kz.kaspilab.fileuploader.model.entity.FileMetadata;
import kz.kaspilab.fileuploader.model.entity.FileStatus;
import kz.kaspilab.fileuploader.repository.FileMetadataRepository;
import kz.kaspilab.fileuploader.service.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileUploadAsyncProcessor {

    private final FileStorageService storageService;
    private final FileMetadataRepository repository;

    @Async("fileUploadExecutor")
    public void process(
            String clientId,
            String idempotencyKey,
            String checksum,
            Path tempFile,
            String originalFilename,
            String contentType,
            Long fileSize
    ) {
        String objectKey = null;

        try {
            objectKey = storageService.upload(tempFile, originalFilename);

            FileMetadata metadata = FileMetadata.builder()
                    .clientId(clientId)
                    .idempotencyKey(idempotencyKey)
                    .checksum(checksum)
                    .bucket("uploads")
                    .objectKey(objectKey)
                    .originalFilename(originalFilename)
                    .contentType(contentType)
                    .fileSize(fileSize)
                    .status(FileStatus.UPLOADED)
                    .processedAt(OffsetDateTime.now())
                    .build();

            repository.save(metadata);

        } catch (Exception e) {
            log.error("Upload failed", e);

            if (objectKey != null) {
                try {
                    storageService.delete(objectKey);
                } catch (Exception ex) {
                    log.error("Compensation failed", ex);
                }
            }
        } finally {
            try {
                Files.deleteIfExists(tempFile);
            } catch (Exception ignored) {
            }
        }
    }
}
