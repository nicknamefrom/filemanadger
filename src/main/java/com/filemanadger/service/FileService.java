package com.filemanadger.service;

import com.filemanadger.controller.request.ShareFileRequest;
import com.filemanadger.controller.response.FileAclEntryResponse;
import com.filemanadger.controller.response.FileMetadataResponse;
import com.filemanadger.controller.response.FileUploadResponse;
import com.filemanadger.entity.User;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface FileService {

    FileUploadResponse upload(MultipartFile file, String ttl, String userAgent, User owner, String algorithm);

    FileUploadResponse replace(UUID fileId, MultipartFile file, String userAgent, User user);

    Resource download(UUID fileId, User user);

    List<FileMetadataResponse> listAccessible(User user);

    void delete(UUID fileId, User user);

    void share(UUID fileId, ShareFileRequest request, User currentUser);

    List<FileAclEntryResponse> listAcl(UUID fileId, User currentUser);

    void revokeShare(UUID fileId, String targetUsername, User currentUser);

    int cleanupExpiredFiles();
}
