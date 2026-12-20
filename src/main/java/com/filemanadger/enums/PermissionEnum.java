package com.filemanadger.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Права доступа к файлу")
public enum PermissionEnum {
    VIEW,
    EDIT
}

