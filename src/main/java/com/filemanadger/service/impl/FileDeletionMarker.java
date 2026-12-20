package com.filemanadger.service.impl;

import com.filemanadger.acl.AclManager;
import com.filemanadger.entity.FileEntity;
import com.filemanadger.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class FileDeletionMarker {

    private final FileRepository fileRepository;
    private final AclManager aclManager;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markDeleted(FileEntity file) {
        UUID fileId = file.getId();
        aclManager.revokeAllForFile(fileId);
        file.setDeleted(true);
        fileRepository.save(file);
    }
}
