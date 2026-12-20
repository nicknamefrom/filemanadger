package com.filemanadger.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "file_acl")
@IdClass(FileAclEntry.FileAclId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileAclEntry {

    @Id
    @Column(name = "file_id", columnDefinition = "UUID")
    private UUID fileId;

    @Id
    @Column(name = "user_id", columnDefinition = "UUID")
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", insertable = false, updatable = false)
    private FileEntity file;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "permission_mask", nullable = false)
    private int permissionMask;

    @Column(name = "granted_by", columnDefinition = "UUID")
    private UUID grantedBy;

    @Column(name = "granted_at", nullable = false)
    private LocalDateTime grantedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileAclId implements Serializable {
        private UUID fileId;
        private UUID userId;
    }
}
