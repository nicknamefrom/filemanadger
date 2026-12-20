package com.filemanadger.acl;

import com.filemanadger.entity.FileAclEntry;
import com.filemanadger.entity.FileEntity;
import com.filemanadger.entity.User;
import com.filemanadger.enums.FilePermission;
import com.filemanadger.exception.ForbiddenOperationException;
import com.filemanadger.repository.FileAclRepository;
import com.filemanadger.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AclManager {

    private final FileAclRepository fileAclRepository;
    private final UserRepository userRepository;

    public void checkPermission(FileEntity file, User user, FilePermission permission) {
        if (!hasPermission(file, user, permission)) {
            throw new ForbiddenOperationException("Недостаточно прав: " + permission.name());
        }
    }

    public boolean hasPermission(FileEntity file, User user, FilePermission permission) {
        return FilePermission.has(getEffectivePermissionMask(file, user), permission);
    }

    public int getEffectivePermissionMask(FileEntity file, User user) {
        if (file.getOwner().getId().equals(user.getId())) {
            return FilePermission.OWNER_MASK;
        }
        Optional<FileAclEntry> entry = fileAclRepository.findByFileIdAndUserId(file.getId(), user.getId());
        if (entry.isEmpty()) {
            return 0;
        }
        FileAclEntry acl = entry.get();
        LocalDateTime now = LocalDateTime.now();
        if (acl.getExpiresAt() != null && acl.getExpiresAt().isBefore(now)) {
            return 0;
        }
        if (file.getExpiresAt() != null && file.getExpiresAt().isBefore(now)) {
            return 0;
        }
        return acl.getPermissionMask();
    }

    public void grantPermission(UUID fileId, User targetUser, int permissionMask, User grantedBy, LocalDateTime expiresAt) {
        if (targetUser.getId().equals(grantedBy.getId())) {
            throw new IllegalArgumentException("Нельзя выдать права самому себе");
        }
        FileAclEntry entry = fileAclRepository.findByFileIdAndUserId(fileId, targetUser.getId())
                .orElseGet(() -> FileAclEntry.builder()
                        .fileId(fileId)
                        .userId(targetUser.getId())
                        .build());
        entry.setPermissionMask(permissionMask);
        entry.setGrantedBy(grantedBy.getId());
        entry.setGrantedAt(LocalDateTime.now());
        entry.setExpiresAt(expiresAt);
        fileAclRepository.save(entry);
    }

    public List<FileAclEntry> listEntries(UUID fileId) {
        return fileAclRepository.findAllByFileId(fileId);
    }

    public void revokePermission(UUID fileId, UUID targetUserId) {
        fileAclRepository.deleteByFileIdAndUserId(fileId, targetUserId);
    }

    public String resolveUsername(UUID userId) {
        return userRepository.findById(userId)
                .map(User::getUsername)
                .orElse(userId.toString());
    }

    public void revokeAllForFile(UUID fileId) {
        fileAclRepository.deleteByFileId(fileId);
    }
}
