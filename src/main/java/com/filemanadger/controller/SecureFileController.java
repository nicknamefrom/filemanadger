package com.filemanadger.controller;

import com.filemanadger.controller.request.ShareFileRequest;
import com.filemanadger.controller.response.FileAclEntryResponse;
import com.filemanadger.controller.response.FileMetadataResponse;
import com.filemanadger.controller.response.FileUploadResponse;
import com.filemanadger.entity.User;
import com.filemanadger.security.CurrentUserService;
import com.filemanadger.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "Защищённые файлы", description = "Курсовой API: загрузка, скачивание, ACL, TTL")
@SecurityRequirement(name = "bearerAuth")
public class SecureFileController {

    private final FileService fileService;
    private final CurrentUserService currentUserService;

    @Operation(summary = "Загрузить и зашифровать файл")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> upload(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "ttl", required = false) String ttl,
            @RequestParam(value = "algorithm", required = false) String algorithm,
            @RequestHeader(value = "User-Agent", defaultValue = "") String userAgent
    ) {
        User user = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(fileService.upload(file, ttl, userAgent, user, algorithm));
    }

    @Operation(summary = "Перезаписать файл (право WRITE)")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> replace(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file,
            @RequestHeader(value = "User-Agent", defaultValue = "") String userAgent
    ) {
        User user = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(fileService.replace(id, file, userAgent, user));
    }

    @Operation(summary = "Скачать и расшифровать файл")
    @GetMapping("/{id}")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        User user = currentUserService.requireCurrentUser();
        Resource resource = fileService.download(id, user);
        String filename = resource.getFilename() != null ? resource.getFilename() : "file";
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @Operation(summary = "Список доступных файлов")
    @GetMapping
    public ResponseEntity<List<FileMetadataResponse>> list() {
        User user = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(fileService.listAccessible(user));
    }

    @Operation(summary = "Удалить файл")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        User user = currentUserService.requireCurrentUser();
        fileService.delete(id, user);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Выдать права на файл")
    @PostMapping("/{id}/share")
    public ResponseEntity<Void> share(@PathVariable UUID id, @Valid @RequestBody ShareFileRequest request) {
        User user = currentUserService.requireCurrentUser();
        fileService.share(id, request, user);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Список выданных прав на файл (ACL)")
    @GetMapping("/{id}/acl")
    public ResponseEntity<List<FileAclEntryResponse>> listAcl(@PathVariable UUID id) {
        User user = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(fileService.listAcl(id, user));
    }

    @Operation(summary = "Отозвать права у пользователя")
    @DeleteMapping("/{id}/share")
    public ResponseEntity<Void> revokeShare(
            @PathVariable UUID id,
            @RequestParam String targetUsername
    ) {
        User user = currentUserService.requireCurrentUser();
        fileService.revokeShare(id, targetUsername, user);
        return ResponseEntity.ok().build();
    }
}
