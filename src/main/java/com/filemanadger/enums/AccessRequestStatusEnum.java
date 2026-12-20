package com.filemanadger.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Статус запроса на доступ к файлу")
public enum AccessRequestStatusEnum {
    PENDING,
    APPROVED,
    REJECTED
}

