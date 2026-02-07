package kz.kaspilab.fileuploader.service.storage;

import java.nio.file.Path;

public interface FileStorageService {

    String upload(Path file, String originalFilename) throws Exception;

    void delete(String objectKey) throws Exception;
}
