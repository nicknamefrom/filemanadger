package com.filemanadger.service.impl;

import com.filemanadger.controller.request.FileRequest;
import com.filemanadger.controller.response.FileResponse;
import com.filemanadger.entity.FileEntity;
import com.filemanadger.entity.User;
import com.filemanadger.repository.FileRepository;
import com.filemanadger.repository.UserRepository;
import com.filemanadger.service.FileMetadataService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class FileMetadataServiceImpl implements FileMetadataService {
    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    @Override
    public List<FileResponse> getAllFiles() {
        return fileRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public FileResponse getFileById(UUID fileId) {
        FileEntity file = fileRepository.findById(fileId)
                .orElseThrow(() -> new EntityNotFoundException("Файл с id " + fileId + " не найден"));
        return toResponse(file);
    }

    @Override
    public FileResponse addFile(FileRequest request) {
        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь (ownerId) с id " + request.ownerId() + " не найден"));

        LocalDateTime now = LocalDateTime.now();
        FileEntity file = FileEntity.builder()
                .id(UUID.randomUUID())
                .owner(owner)
                .filename(request.filename())
                .fileSize(request.fileSize())
                .storagePath(request.storagePath())
                .algorithm(request.algorithm())
                .hash(request.hash())
                .expiresAt(request.expiresAt())
                .createdAt(now)
                .build();

        FileEntity saved = fileRepository.save(file);
        return toResponse(saved);
    }

    @Override
    public FileResponse updateFile(UUID fileId, FileRequest request) {
        FileEntity file = fileRepository.findById(fileId)
                .orElseThrow(() -> new EntityNotFoundException("Файл с id " + fileId + " не найден"));

        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь (ownerId) с id " + request.ownerId() + " не найден"));

        file.setOwner(owner);
        file.setFilename(request.filename());
        file.setFileSize(request.fileSize());
        file.setStoragePath(request.storagePath());
        file.setAlgorithm(request.algorithm());
        file.setHash(request.hash());
        file.setExpiresAt(request.expiresAt());

        FileEntity updated = fileRepository.save(file);
        return toResponse(updated);
    }

    @Override
    public void deleteFileById(UUID fileId) {
        FileEntity file = fileRepository.findById(fileId)
                .orElseThrow(() -> new EntityNotFoundException("Файл с id " + fileId + " не найден"));
        fileRepository.delete(file);
    }

    private FileResponse toResponse(FileEntity file) {
        return new FileResponse(
                file.getId(),
                file.getOwner().getId(),
                file.getFilename(),
                file.getFileSize(),
                file.getStoragePath(),
                file.getAlgorithm(),
                file.getHash(),
                file.getExpiresAt(),
                file.getCreatedAt()
        );
    }
}

