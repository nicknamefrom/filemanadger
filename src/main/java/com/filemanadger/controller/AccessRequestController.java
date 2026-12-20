package com.filemanadger.controller;

import com.filemanadger.controller.request.AccessRequestRequest;
import com.filemanadger.controller.response.AccessRequestResponse;
import com.filemanadger.controller.response.ErrorResponse;
import com.filemanadger.service.AccessRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/access-requests")
@Tag(name = "AccessRequests", description = "CRUD операции для запросов на доступ")
public class AccessRequestController {
    private final AccessRequestService accessRequestService;

    @Operation(summary = "Создание запроса на доступ", description = "Создаёт новую запись запроса на доступ")
    @ApiResponse(responseCode = "201", description = "Запрос успешно создан",
            content = @Content(schema = @Schema(implementation = AccessRequestResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Файл или пользователь не найдены",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<AccessRequestResponse> create(@Valid @RequestBody AccessRequestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accessRequestService.addAccessRequest(request));
    }

    @Operation(summary = "Получение запроса на доступ по ID", description = "Возвращает запрос на доступ по идентификатору")
    @ApiResponse(responseCode = "200", description = "Запрос найден",
            content = @Content(schema = @Schema(implementation = AccessRequestResponse.class)))
    @ApiResponse(responseCode = "404", description = "Запрос не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<AccessRequestResponse> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(accessRequestService.getAccessRequestById(parseUuidId(id)));
    }

    @Operation(summary = "Получение всех запросов на доступ", description = "Возвращает список запросов на доступ")
    @ApiResponse(responseCode = "200", description = "Список запросов",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = AccessRequestResponse.class))))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public ResponseEntity<List<AccessRequestResponse>> getAll() {
        return ResponseEntity.ok(accessRequestService.getAllAccessRequests());
    }

    @Operation(summary = "Обновление запроса на доступ", description = "Полностью обновляет запись запроса по ID")
    @ApiResponse(responseCode = "200", description = "Запрос успешно обновлён",
            content = @Content(schema = @Schema(implementation = AccessRequestResponse.class)))
    @ApiResponse(responseCode = "404", description = "Запрос не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public ResponseEntity<AccessRequestResponse> update(@PathVariable("id") String id,
                                                           @Valid @RequestBody AccessRequestRequest request) {
        return ResponseEntity.ok(accessRequestService.updateAccessRequest(parseUuidId(id), request));
    }

    @Operation(summary = "Удаление запроса на доступ", description = "Удаляет запись запроса на доступ по ID")
    @ApiResponse(responseCode = "204", description = "Запрос успешно удалён")
    @ApiResponse(responseCode = "404", description = "Запрос не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        accessRequestService.deleteAccessRequestById(parseUuidId(id));
        return ResponseEntity.noContent().build();
    }

    private UUID parseUuidId(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Некорректный id. Ожидается UUID");
        }
    }
}

