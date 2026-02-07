package kz.kaspilab.fileuploader.service;

import kz.kaspilab.fileuploader.model.dto.FileUploadRequest;
import kz.kaspilab.fileuploader.model.dto.FileUploadResponse;

public interface FileUploadService {
    FileUploadResponse uploadAsync(FileUploadRequest request);
}
