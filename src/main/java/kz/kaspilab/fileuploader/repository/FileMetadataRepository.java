package kz.kaspilab.fileuploader.repository;

import kz.kaspilab.fileuploader.model.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {

    boolean existsByIdempotencyKey(String idempotencyKey);

    boolean existsByClientIdAndChecksum(String clientId, String checksum);
}
