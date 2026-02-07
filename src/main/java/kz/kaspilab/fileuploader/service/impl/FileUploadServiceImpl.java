package kz.kaspilab.fileuploader.service.impl;

import kz.kaspilab.fileuploader.model.dto.FileUploadRequest;
import kz.kaspilab.fileuploader.model.dto.FileUploadResponse;
import kz.kaspilab.fileuploader.repository.FileMetadataRepository;
import kz.kaspilab.fileuploader.service.FileUploadService;
import kz.kaspilab.fileuploader.service.async.FileUploadAsyncProcessor;
import kz.kaspilab.fileuploader.util.ChecksumUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileUploadServiceImpl implements FileUploadService {

    private final FileMetadataRepository repository;
    private final FileUploadAsyncProcessor asyncProcessor;

    @Override
    public FileUploadResponse uploadAsync(FileUploadRequest request) {
        MultipartFile file = request.file();
        String clientId = request.clientId();
        String key = request.idempotencyKey() != null
                ? request.idempotencyKey()
                : UUID.randomUUID().toString();

        if (repository.existsByIdempotencyKey(key)) {
            return FileUploadResponse.alreadyProcessed(key);
        }

        try {
            Path tempFile = Files.createTempFile("upload-", ".tmp");
            file.transferTo(tempFile);

            String checksum = ChecksumUtil.sha256(tempFile);

            if (repository.existsByClientIdAndChecksum(clientId, checksum)) {
                Files.deleteIfExists(tempFile);
                return FileUploadResponse.alreadyProcessed(key);
            }

            asyncProcessor.process(
                    clientId,
                    key,
                    checksum,
                    tempFile,
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getSize()
            );

            return FileUploadResponse.accepted(key);

        } catch (Exception e) {
            return FileUploadResponse.failed(e.getMessage());
        }
    }
}
