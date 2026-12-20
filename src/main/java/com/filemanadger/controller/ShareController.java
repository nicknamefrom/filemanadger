package com.filemanadger.controller;

import com.filemanadger.controller.request.ShareRequest;
import com.filemanadger.controller.response.ErrorResponse;
import com.filemanadger.controller.response.ShareResponse;
import com.filemanadger.service.ShareService;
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
@RequestMapping("/api/v1/shares")
@Tag(name = "Shares", description = "CRUD операции для шаринга файлов")
public class ShareController {
    private final ShareService shareService;

    @Operation(summary = "Создание шаринга", description = "Создаёт новую запись шаринга файла")
    @ApiResponse(responseCode = "201", description = "Шаринг успешно создан",
            content = @Content(schema = @Schema(implementation = ShareResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Файл не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<ShareResponse> create(@Valid @RequestBody ShareRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shareService.addShare(request));
    }

    @Operation(summary = "Получение шаринга по ID", description = "Возвращает запись шаринга по идентификатору")
    @ApiResponse(responseCode = "200", description = "Шаринг найден",
            content = @Content(schema = @Schema(implementation = ShareResponse.class)))
    @ApiResponse(responseCode = "404", description = "Шаринг не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<ShareResponse> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(shareService.getShareById(parseUuidId(id)));
    }

    @Operation(summary = "Получение всех шарингов", description = "Возвращает список всех записей шаринга")
    @ApiResponse(responseCode = "200", description = "Список шарингов",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ShareResponse.class))))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public ResponseEntity<List<ShareResponse>> getAll() {
        return ResponseEntity.ok(shareService.getAllShares());
    }

    @Operation(summary = "Обновление шаринга", description = "Полностью обновляет запись шаринга по ID")
    @ApiResponse(responseCode = "200", description = "Шаринг успешно обновлён",
            content = @Content(schema = @Schema(implementation = ShareResponse.class)))
    @ApiResponse(responseCode = "404", description = "Шаринг или файл не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public ResponseEntity<ShareResponse> update(@PathVariable("id") String id,
                                                   @Valid @RequestBody ShareRequest request) {
        return ResponseEntity.ok(shareService.updateShare(parseUuidId(id), request));
    }

    @Operation(summary = "Удаление шаринга", description = "Удаляет запись шаринга по ID")
    @ApiResponse(responseCode = "204", description = "Шаринг успешно удалён")
    @ApiResponse(responseCode = "404", description = "Шаринг не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        shareService.deleteShareById(parseUuidId(id));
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

