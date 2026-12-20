package com.filemanadger.service;

import com.filemanadger.controller.request.FileRequest;
import com.filemanadger.controller.response.FileResponse;

import java.util.List;
import java.util.UUID;

public interface FileMetadataService {
    List<FileResponse> getAllFiles();

    FileResponse getFileById(UUID fileId);

    FileResponse addFile(FileRequest request);

    FileResponse updateFile(UUID fileId, FileRequest request);

    void deleteFileById(UUID fileId);
}

