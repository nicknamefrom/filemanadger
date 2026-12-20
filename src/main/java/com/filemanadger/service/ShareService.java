package com.filemanadger.service;

import com.filemanadger.controller.request.ShareRequest;
import com.filemanadger.controller.response.ShareResponse;

import java.util.List;
import java.util.UUID;

public interface ShareService {
    List<ShareResponse> getAllShares();

    ShareResponse getShareById(UUID shareId);

    ShareResponse addShare(ShareRequest request);

    ShareResponse updateShare(UUID shareId, ShareRequest request);

    void deleteShareById(UUID shareId);
}

