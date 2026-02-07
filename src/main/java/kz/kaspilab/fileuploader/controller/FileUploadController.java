package kz.kaspilab.fileuploader.controller;

import kz.kaspilab.fileuploader.model.dto.FileUploadRequest;
import kz.kaspilab.fileuploader.model.dto.FileUploadResponse;
import kz.kaspilab.fileuploader.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> upload(
            @RequestPart MultipartFile file,
            @RequestHeader("Client-Id") String clientId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        FileUploadRequest request =
                new FileUploadRequest(file, clientId, idempotencyKey);

        return ResponseEntity.accepted()
                .body(fileUploadService.uploadAsync(request));
    }
}
