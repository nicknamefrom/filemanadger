package com.filemanadger.service.impl;

import com.filemanadger.acl.AclManager;
import com.filemanadger.controller.request.ShareFileRequest;
import com.filemanadger.controller.response.FileAclEntryResponse;
import com.filemanadger.controller.response.FileMetadataResponse;
import com.filemanadger.controller.response.FileUploadResponse;
import com.filemanadger.crypto.EncryptionAlgorithm;
import com.filemanadger.crypto.EncryptionContext;
import com.filemanadger.crypto.EncryptionStrategy;
import com.filemanadger.crypto.EncryptionStrategyFactory;
import com.filemanadger.crypto.MasterKeyService;
import com.filemanadger.entity.FileEntity;
import com.filemanadger.entity.User;
import com.filemanadger.enums.FilePermission;
import com.filemanadger.enums.Role;
import com.filemanadger.exception.ForbiddenOperationException;
import com.filemanadger.repository.FileRepository;
import com.filemanadger.repository.UserRepository;
import com.filemanadger.security.AccessLevels;
import com.filemanadger.service.FileService;
import com.filemanadger.storage.FileStorageService;
import com.filemanadger.util.DurationFormat;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final EncryptionStrategyFactory strategyFactory;
    private final MasterKeyService masterKeyService;
    private final FileStorageService fileStorageService;
    private final AclManager aclManager;
    private final FileDeletionMarker fileDeletionMarker;

    @Value("${app.files.default-ttl-seconds:604800}")
    private long defaultTtlSeconds;

    @Override
    @Transactional
    public FileUploadResponse upload(MultipartFile file, String ttl, String userAgent, User owner, String algorithm) {
        long uploadStartNanos = System.nanoTime();
        try {
            UUID fileId = UUID.randomUUID();
            long size = file.getSize();
            String mediaType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
            long ttlSeconds = (ttl != null && !ttl.isBlank())
                    ? DurationFormat.parseToSeconds(ttl)
                    : defaultTtlSeconds;

            EncryptionContext context = new EncryptionContext(
                    size,
                    mediaType,
                    owner.getAccessLevel(),
                    ttlSeconds,
                    userAgent != null ? userAgent : ""
            );
            EncryptionStrategy strategy = resolveUploadStrategy(owner, context, algorithm);
            byte[] fileKey = masterKeyService.generateFileKey();
            byte[] iv = strategy.generateIv();

            try (InputStream plain = file.getInputStream();
                 OutputStream rawOut = fileStorageService.openForWrite(fileId);
                 CipherOutputStream encryptedOut = strategy.encryptingStream(rawOut, fileKey, iv)) {
                plain.transferTo(encryptedOut);
            }

            LocalDateTime now = LocalDateTime.now();
            boolean confidential = owner.getAccessLevel() >= AccessLevels.GOST;
            long uploadDurationMs = (System.nanoTime() - uploadStartNanos) / 1_000_000L;
            FileEntity entity = FileEntity.builder()
                    .id(fileId)
                    .owner(owner)
                    .filename(file.getOriginalFilename() != null ? file.getOriginalFilename() : "file")
                    .fileSize(size)
                    .storagePath(fileStorageService.resolvePath(fileId).toString())
                    .algorithm(strategy.algorithm().displayName())
                    .mediaType(mediaType)
                    .encryptedKey(masterKeyService.wrapKey(fileKey))
                    .iv(iv)
                    .confidential(confidential)
                    .deleted(false)
                    .expiresAt(now.plusSeconds(ttlSeconds))
                    .createdAt(now)
                    .uploadDurationMs(uploadDurationMs)
                    .build();
            fileRepository.save(entity);
            return new FileUploadResponse(
                    fileId,
                    entity.getFilename(),
                    entity.getAlgorithm(),
                    entity.getExpiresAt(),
                    uploadDurationMs
            );
        } catch (Exception e) {
            throw new IllegalStateException("Ошибка загрузки файла", e);
        }
    }

    @Override
    @Transactional
    public FileUploadResponse replace(UUID fileId, MultipartFile file, String userAgent, User user) {
        FileEntity entity = findActiveFile(fileId);
        aclManager.checkPermission(entity, user, FilePermission.WRITE);
        long uploadStartNanos = System.nanoTime();
        try {
            long size = file.getSize();
            String mediaType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
            long ttlSeconds = entity.getExpiresAt() != null
                    ? java.time.Duration.between(LocalDateTime.now(), entity.getExpiresAt()).getSeconds()
                    : defaultTtlSeconds;
            if (ttlSeconds < 0) {
                ttlSeconds = 0;
            }

            EncryptionContext context = new EncryptionContext(
                    size,
                    mediaType,
                    user.getAccessLevel(),
                    ttlSeconds,
                    userAgent != null ? userAgent : ""
            );
            EncryptionStrategy strategy = strategyFactory.selectStrategy(context);
            byte[] fileKey = masterKeyService.generateFileKey();
            byte[] iv = strategy.generateIv();

            try {
                fileStorageService.secureDelete(fileId, entity.isConfidential());
            } catch (Exception e) {
                log.warn("Не удалось удалить старую копию {} перед перезаписью: {}", fileId, e.getMessage());
            }

            try (InputStream plain = file.getInputStream();
                 OutputStream rawOut = fileStorageService.openForWrite(fileId);
                 CipherOutputStream encryptedOut = strategy.encryptingStream(rawOut, fileKey, iv)) {
                plain.transferTo(encryptedOut);
            }

            long uploadDurationMs = (System.nanoTime() - uploadStartNanos) / 1_000_000L;
            entity.setFilename(file.getOriginalFilename() != null ? file.getOriginalFilename() : entity.getFilename());
            entity.setFileSize(size);
            entity.setAlgorithm(strategy.algorithm().displayName());
            entity.setMediaType(mediaType);
            entity.setEncryptedKey(masterKeyService.wrapKey(fileKey));
            entity.setIv(iv);
            entity.setUploadDurationMs(uploadDurationMs);
            fileRepository.save(entity);

            return new FileUploadResponse(
                    fileId,
                    entity.getFilename(),
                    entity.getAlgorithm(),
                    entity.getExpiresAt(),
                    uploadDurationMs
            );
        } catch (Exception e) {
            throw new IllegalStateException("Ошибка перезаписи файла", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Resource download(UUID fileId, User user) {
        FileEntity file = findActiveFile(fileId);
        aclManager.checkPermission(file, user, FilePermission.READ);
        try {
            EncryptionStrategy strategy = resolveStrategyForFile(file);
            byte[] fileKey = masterKeyService.unwrapKey(file.getEncryptedKey());
            byte[] plain;
            try (InputStream raw = fileStorageService.openForRead(fileId);
                 CipherInputStream decrypted = strategy.decryptingStream(raw, fileKey, file.getIv())) {
                plain = decrypted.readAllBytes();
            }
            return new ByteArrayResource(plain) {
                @Override
                public String getFilename() {
                    return file.getFilename();
                }
            };
        } catch (Exception e) {
            log.error("Download failed for file {}", fileId, e);
            throw new IllegalStateException("Ошибка скачивания файла", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileMetadataResponse> listAccessible(User user) {
        LocalDateTime now = LocalDateTime.now();
        return fileRepository.findAccessibleByUser(user.getId(), now).stream()
                .map(f -> toMetadata(f, user))
                .toList();
    }

    @Override
    public void delete(UUID fileId, User user) {
        FileEntity file = findFileForDelete(fileId);
        aclManager.checkPermission(file, user, FilePermission.DELETE);
        removeFile(file);
    }

    @Override
    @Transactional
    public void share(UUID fileId, ShareFileRequest request, User currentUser) {
        FileEntity file = findActiveFile(fileId);
        aclManager.checkPermission(file, currentUser, FilePermission.SHARE);
        User target = userRepository.findByUsername(request.targetUsername().trim())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + request.targetUsername()));
        if (file.getOwner().getId().equals(target.getId())) {
            throw new IllegalArgumentException("Владелец файла уже имеет все права");
        }
        int mask = parsePermissions(request.permissions());
        LocalDateTime aclExpires = resolveAclExpiresAt(file, request.expiresAt());
        aclManager.grantPermission(fileId, target, mask, currentUser, aclExpires);
    }

    /** Срок прав не дольше срока жизни файла; по умолчанию совпадает с ним. */
    private LocalDateTime resolveAclExpiresAt(FileEntity file, LocalDateTime requested) {
        LocalDateTime fileExpires = file.getExpiresAt();
        if (fileExpires == null) {
            return requested;
        }
        if (requested == null || requested.isAfter(fileExpires)) {
            return fileExpires;
        }
        return requested;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileAclEntryResponse> listAcl(UUID fileId, User currentUser) {
        FileEntity file = findActiveFile(fileId);
        aclManager.checkPermission(file, currentUser, FilePermission.SHARE);
        return aclManager.listEntries(fileId).stream()
                .map(entry -> new FileAclEntryResponse(
                        aclManager.resolveUsername(entry.getUserId()),
                        FilePermission.toNames(entry.getPermissionMask()),
                        entry.getExpiresAt()
                ))
                .toList();
    }

    @Override
    @Transactional
    public void revokeShare(UUID fileId, String targetUsername, User currentUser) {
        FileEntity file = findActiveFile(fileId);
        aclManager.checkPermission(file, currentUser, FilePermission.SHARE);
        User target = userRepository.findByUsername(targetUsername.trim())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + targetUsername));
        if (file.getOwner().getId().equals(target.getId())) {
            throw new IllegalArgumentException("Нельзя отозвать права у владельца файла");
        }
        aclManager.revokePermission(fileId, target.getId());
    }

    @Override
    @Transactional
    public int cleanupExpiredFiles() {
        List<FileEntity> expired = fileRepository.findExpiredNotDeleted(LocalDateTime.now());
        if (expired.isEmpty()) {
            return 0;
        }
        log.info("Автоудаление: найдено {} просроченных файл(ов)", expired.size());
        int count = 0;
        for (FileEntity file : expired) {
            try {
                removeFile(file);
                count++;
                log.info(
                        "Автоудаление: удалён файл id={}, имя='{}', владелец={}, срок истёк {}",
                        file.getId(),
                        file.getFilename(),
                        file.getOwner().getUsername(),
                        file.getExpiresAt()
                );
            } catch (Exception e) {
                log.error("Автоудаление: не удалось удалить файл id={}", file.getId(), e);
            }
        }
        if (count > 0) {
            log.info("Автоудаление: завершено, удалено {} из {}", count, expired.size());
        }
        return count;
    }

    private void removeFile(FileEntity file) {
        UUID fileId = file.getId();
        boolean confidential = file.isConfidential();

        fileDeletionMarker.markDeleted(file);

        try {
            fileStorageService.secureDelete(fileId, confidential);
        } catch (Exception e) {
            log.warn("Не удалось удалить файл с диска {} (запись в БД уже помечена удалённой): {}", fileId, e.getMessage());
        }
    }

    private FileEntity findFileForDelete(UUID fileId) {
        FileEntity file = fileRepository.findByIdWithOwner(fileId)
                .orElseThrow(() -> new EntityNotFoundException("Файл не найден"));
        if (file.isDeleted()) {
            throw new EntityNotFoundException("Файл удалён");
        }
        return file;
    }

    private FileEntity findActiveFile(UUID fileId) {
        FileEntity file = fileRepository.findByIdWithOwner(fileId)
                .orElseThrow(() -> new EntityNotFoundException("Файл не найден"));
        if (file.isDeleted()) {
            throw new EntityNotFoundException("Файл удалён");
        }
        if (file.getExpiresAt() != null && file.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new EntityNotFoundException("Срок жизни файла истёк");
        }
        return file;
    }

    private EncryptionStrategy resolveStrategyForFile(FileEntity file) {
        EncryptionAlgorithm algo = Arrays.stream(EncryptionAlgorithm.values())
                .filter(a -> a.displayName().equals(file.getAlgorithm()))
                .findFirst()
                .orElse(EncryptionAlgorithm.AES_256_GCM);
        return strategyFactory.getStrategy(algo);
    }

    private FileMetadataResponse toMetadata(FileEntity file, User user) {
        boolean isOwner = user.getId().equals(file.getOwner().getId());
        int mask = aclManager.getEffectivePermissionMask(file, user);
        return new FileMetadataResponse(
                file.getId(),
                file.getFilename(),
                file.getFileSize(),
                file.getAlgorithm(),
                file.getMediaType(),
                file.getExpiresAt(),
                file.getCreatedAt(),
                isOwner,
                FilePermission.toNames(mask),
                FilePermission.has(mask, FilePermission.DELETE),
                FilePermission.has(mask, FilePermission.WRITE),
                FilePermission.has(mask, FilePermission.SHARE),
                file.getUploadDurationMs()
        );
    }

    private EncryptionStrategy resolveUploadStrategy(User owner, EncryptionContext context, String algorithm) {
        if (algorithm == null || algorithm.isBlank()) {
            return strategyFactory.selectStrategy(context);
        }
        if (owner.getRole() != Role.ADMIN && owner.getAccessLevel() < AccessLevels.ADMIN) {
            throw new ForbiddenOperationException("Выбор алгоритма шифрования доступен только администратору");
        }
        return strategyFactory.getStrategy(parseAlgorithm(algorithm));
    }

    private EncryptionAlgorithm parseAlgorithm(String value) {
        String trimmed = value.trim();
        try {
            return EncryptionAlgorithm.valueOf(trimmed.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Arrays.stream(EncryptionAlgorithm.values())
                    .filter(a -> a.displayName().equalsIgnoreCase(trimmed))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Неизвестный алгоритм. Допустимо: AES_256_GCM, GOST_28147_89, CHACHA20_POLY1305"));
        }
    }

    private int parsePermissions(String permissions) {
        String[] parts = java.util.Arrays.stream(permissions.split("[,;\\s]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
        if (parts.length == 0) {
            throw new IllegalArgumentException("Укажите хотя бы одно право: READ, WRITE, DELETE, SHARE");
        }
        return FilePermission.fromNames(parts);
    }
}
