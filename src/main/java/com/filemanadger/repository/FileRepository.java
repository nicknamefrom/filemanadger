package com.filemanadger.repository;

import com.filemanadger.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, UUID> {

    @Query("SELECT f FROM FileEntity f JOIN FETCH f.owner WHERE f.id = :id")
    Optional<FileEntity> findByIdWithOwner(@Param("id") UUID id);

    @Query("""
            SELECT f FROM FileEntity f
            JOIN FETCH f.owner
            WHERE f.deleted = false
            AND f.expiresAt IS NOT NULL
            AND f.expiresAt < :now
            """)
    List<FileEntity> findExpiredNotDeleted(LocalDateTime now);

    @Query("""
            SELECT f FROM FileEntity f
            JOIN FETCH f.owner o
            WHERE f.deleted = false
            AND (f.expiresAt IS NULL OR f.expiresAt >= :now)
            AND (
                o.id = :userId
                OR f.id IN (
                    SELECT a.fileId FROM FileAclEntry a
                    WHERE a.userId = :userId
                    AND (a.expiresAt IS NULL OR a.expiresAt >= :now)
                )
            )
            """)
    List<FileEntity> findAccessibleByUser(@Param("userId") UUID userId, @Param("now") LocalDateTime now);
}

