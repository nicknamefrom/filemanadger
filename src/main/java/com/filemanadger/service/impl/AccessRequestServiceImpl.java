package com.filemanadger.service.impl;

import com.filemanadger.controller.request.AccessRequestRequest;
import com.filemanadger.controller.response.AccessRequestResponse;
import com.filemanadger.entity.AccessRequest;
import com.filemanadger.entity.FileEntity;
import com.filemanadger.entity.User;
import com.filemanadger.repository.AccessRequestRepository;
import com.filemanadger.repository.FileRepository;
import com.filemanadger.repository.UserRepository;
import com.filemanadger.service.AccessRequestService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class AccessRequestServiceImpl implements AccessRequestService {
    private final AccessRequestRepository accessRequestRepository;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    @Override
    public List<AccessRequestResponse> getAllAccessRequests() {
        return accessRequestRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public AccessRequestResponse getAccessRequestById(UUID accessRequestId) {
        AccessRequest accessRequest = accessRequestRepository.findById(accessRequestId)
                .orElseThrow(() -> new EntityNotFoundException("Access request с id " + accessRequestId + " не найден"));
        return toResponse(accessRequest);
    }

    @Override
    public AccessRequestResponse addAccessRequest(AccessRequestRequest request) {
        FileEntity file = fileRepository.findById(request.fileId())
                .orElseThrow(() -> new EntityNotFoundException("Файл с id " + request.fileId() + " не найден"));

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id " + request.userId() + " не найден"));

        User reviewedBy = null;
        if (request.reviewedById() != null) {
            reviewedBy = userRepository.findById(request.reviewedById())
                    .orElseThrow(() -> new EntityNotFoundException("Пользователь (reviewedById) с id " + request.reviewedById() + " не найден"));
        }

        LocalDateTime now = LocalDateTime.now();
        AccessRequest accessRequest = AccessRequest.builder()
                .id(UUID.randomUUID())
                .file(file)
                .user(user)
                .status(request.status())
                .requestMessage(request.requestMessage())
                .reviewedBy(reviewedBy)
                .responseMessage(request.responseMessage())
                .reviewedAt(request.reviewedAt())
                .expiresAt(request.expiresAt())
                .createdAt(now)
                .build();

        AccessRequest saved = accessRequestRepository.save(accessRequest);
        return toResponse(saved);
    }

    @Override
    public AccessRequestResponse updateAccessRequest(UUID accessRequestId, AccessRequestRequest request) {
        AccessRequest accessRequest = accessRequestRepository.findById(accessRequestId)
                .orElseThrow(() -> new EntityNotFoundException("Access request с id " + accessRequestId + " не найден"));

        FileEntity file = fileRepository.findById(request.fileId())
                .orElseThrow(() -> new EntityNotFoundException("Файл с id " + request.fileId() + " не найден"));

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id " + request.userId() + " не найден"));

        User reviewedBy = null;
        if (request.reviewedById() != null) {
            reviewedBy = userRepository.findById(request.reviewedById())
                    .orElseThrow(() -> new EntityNotFoundException("Пользователь (reviewedById) с id " + request.reviewedById() + " не найден"));
        }

        accessRequest.setFile(file);
        accessRequest.setUser(user);
        accessRequest.setStatus(request.status());
        accessRequest.setRequestMessage(request.requestMessage());
        accessRequest.setReviewedBy(reviewedBy);
        accessRequest.setResponseMessage(request.responseMessage());
        accessRequest.setReviewedAt(request.reviewedAt());
        accessRequest.setExpiresAt(request.expiresAt());

        AccessRequest updated = accessRequestRepository.save(accessRequest);
        return toResponse(updated);
    }

    @Override
    public void deleteAccessRequestById(UUID accessRequestId) {
        AccessRequest accessRequest = accessRequestRepository.findById(accessRequestId)
                .orElseThrow(() -> new EntityNotFoundException("Access request с id " + accessRequestId + " не найден"));
        accessRequestRepository.delete(accessRequest);
    }

    private AccessRequestResponse toResponse(AccessRequest accessRequest) {
        UUID reviewedById = accessRequest.getReviewedBy() != null ? accessRequest.getReviewedBy().getId() : null;

        return new AccessRequestResponse(
                accessRequest.getId(),
                accessRequest.getFile().getId(),
                accessRequest.getUser().getId(),
                accessRequest.getStatus(),
                accessRequest.getRequestMessage(),
                reviewedById,
                accessRequest.getResponseMessage(),
                accessRequest.getReviewedAt(),
                accessRequest.getExpiresAt(),
                accessRequest.getCreatedAt()
        );
    }
}

