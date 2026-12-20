package com.filemanadger.service.impl;

import com.filemanadger.controller.request.ShareRequest;
import com.filemanadger.controller.response.ShareResponse;
import com.filemanadger.entity.FileEntity;
import com.filemanadger.entity.Share;
import com.filemanadger.repository.FileRepository;
import com.filemanadger.repository.ShareRepository;
import com.filemanadger.service.ShareService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ShareServiceImpl implements ShareService {
    private final ShareRepository shareRepository;
    private final FileRepository fileRepository;

    @Override
    public List<ShareResponse> getAllShares() {
        return shareRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ShareResponse getShareById(UUID shareId) {
        Share share = shareRepository.findById(shareId)
                .orElseThrow(() -> new EntityNotFoundException("Шаринг с id " + shareId + " не найден"));
        return toResponse(share);
    }

    @Override
    public ShareResponse addShare(ShareRequest request) {
        FileEntity file = fileRepository.findById(request.fileId())
                .orElseThrow(() -> new EntityNotFoundException("Файл с id " + request.fileId() + " не найден"));

        LocalDateTime now = LocalDateTime.now();
        Share share = Share.builder()
                .id(UUID.randomUUID())
                .file(file)
                .sharedWithEmail(request.sharedWithEmail())
                .permission(request.permission())
                .token(request.token())
                .expiresAt(request.expiresAt())
                .createdAt(now)
                .build();

        Share saved = shareRepository.save(share);
        return toResponse(saved);
    }

    @Override
    public ShareResponse updateShare(UUID shareId, ShareRequest request) {
        Share share = shareRepository.findById(shareId)
                .orElseThrow(() -> new EntityNotFoundException("Шаринг с id " + shareId + " не найден"));

        FileEntity file = fileRepository.findById(request.fileId())
                .orElseThrow(() -> new EntityNotFoundException("Файл с id " + request.fileId() + " не найден"));

        share.setFile(file);
        share.setSharedWithEmail(request.sharedWithEmail());
        share.setPermission(request.permission());
        share.setToken(request.token());
        share.setExpiresAt(request.expiresAt());

        Share updated = shareRepository.save(share);
        return toResponse(updated);
    }

    @Override
    public void deleteShareById(UUID shareId) {
        Share share = shareRepository.findById(shareId)
                .orElseThrow(() -> new EntityNotFoundException("Шаринг с id " + shareId + " не найден"));
        shareRepository.delete(share);
    }

    private ShareResponse toResponse(Share share) {
        return new ShareResponse(
                share.getId(),
                share.getFile().getId(),
                share.getSharedWithEmail(),
                share.getPermission(),
                share.getToken(),
                share.getExpiresAt(),
                share.getCreatedAt()
        );
    }
}

