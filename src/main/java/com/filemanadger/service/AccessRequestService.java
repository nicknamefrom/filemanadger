package com.filemanadger.service;

import com.filemanadger.controller.request.AccessRequestRequest;
import com.filemanadger.controller.response.AccessRequestResponse;

import java.util.List;
import java.util.UUID;

public interface AccessRequestService {
    List<AccessRequestResponse> getAllAccessRequests();

    AccessRequestResponse getAccessRequestById(UUID accessRequestId);

    AccessRequestResponse addAccessRequest(AccessRequestRequest request);

    AccessRequestResponse updateAccessRequest(UUID accessRequestId, AccessRequestRequest request);

    void deleteAccessRequestById(UUID accessRequestId);
}

