package com.filemanadger.repository;

import com.filemanadger.entity.FileAclEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FileAclRepository extends JpaRepository<FileAclEntry, FileAclEntry.FileAclId> {

    Optional<FileAclEntry> findByFileIdAndUserId(UUID fileId, UUID userId);

    List<FileAclEntry> findAllByFileId(UUID fileId);

    void deleteByFileId(UUID fileId);

    void deleteByFileIdAndUserId(UUID fileId, UUID userId);
}
