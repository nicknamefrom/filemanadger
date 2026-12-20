package com.filemanadger.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "files",
        indexes = {
                @Index(name = "idx_files_owner_id", columnList = "owner_id"),
                @Index(name = "idx_files_filename", columnList = "filename")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileEntity {
    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "filename", nullable = false, length = 512)
    private String filename;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "storage_path", nullable = false, length = 1024)
    private String storagePath;

    @Column(name = "algorithm", nullable = false, length = 50)
    private String algorithm;

    @Column(name = "hash", length = 50)
    private String hash;

    @Column(name = "media_type", length = 255)
    private String mediaType;

    @Column(name = "encrypted_key")
    private byte[] encryptedKey;

    @Column(name = "iv")
    private byte[] iv;

    @Column(name = "confidential", nullable = false)
    private boolean confidential;

    @Column(name = "deleted", nullable = false)
    private boolean deleted;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** Время обработки загрузки на сервере (мс); null у файлов, загруженных до введения поля */
    @Column(name = "upload_duration_ms")
    private Long uploadDurationMs;
}

