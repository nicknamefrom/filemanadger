package com.filemanadger.controller;

import com.filemanadger.controller.request.FileRequest;
import com.filemanadger.controller.response.ErrorResponse;
import com.filemanadger.controller.response.FileResponse;
import com.filemanadger.service.FileMetadataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
@RequestMapping("/api/v1/files")
@Tag(name = "Файлы", description = "Метаданные файлов в файлообменнике (доступ по ролям)")
@SecurityRequirement(name = "bearerAuth")
public class FileController {
    private final FileMetadataService fileService;

    @Operation(summary = "Создать запись о файле", description = "Только ADMIN. Требуется JWT.")
    @ApiResponse(responseCode = "201", description = "Файл успешно создан",
            content = @Content(schema = @Schema(implementation = FileResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Не аутентифицирован")
    @ApiResponse(responseCode = "403", description = "Недостаточно прав")
    @ApiResponse(responseCode = "404", description = "Владелец файла не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<FileResponse> create(@Valid @RequestBody FileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fileService.addFile(request));
    }

    @Operation(summary = "Получить файл по ID", description = "Доступ: USER, ADMIN. Требуется JWT.")
    @ApiResponse(responseCode = "200", description = "Файл найден",
            content = @Content(schema = @Schema(implementation = FileResponse.class)))
    @ApiResponse(responseCode = "401", description = "Не аутентифицирован")
    @ApiResponse(responseCode = "403", description = "Недостаточно прав")
    @ApiResponse(responseCode = "404", description = "Файл не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<FileResponse> getById(@PathVariable("id") String id) {
        return ResponseEntity.ok(fileService.getFileById(parseUuidId(id)));
    }

    @Operation(summary = "Список файлов", description = "Доступ: USER, ADMIN. Требуется JWT.")
    @ApiResponse(responseCode = "200", description = "Список файлов",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = FileResponse.class))))
    @ApiResponse(responseCode = "401", description = "Не аутентифицирован")
    @ApiResponse(responseCode = "403", description = "Недостаточно прав")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public ResponseEntity<List<FileResponse>> getAll() {
        return ResponseEntity.ok(fileService.getAllFiles());
    }

    @Operation(summary = "Обновить запись о файле", description = "Только ADMIN. Требуется JWT.")
    @ApiResponse(responseCode = "200", description = "Файл успешно обновлён",
            content = @Content(schema = @Schema(implementation = FileResponse.class)))
    @ApiResponse(responseCode = "401", description = "Не аутентифицирован")
    @ApiResponse(responseCode = "403", description = "Недостаточно прав")
    @ApiResponse(responseCode = "404", description = "Файл или владелец не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public ResponseEntity<FileResponse> update(@PathVariable("id") String id,
                                                 @Valid @RequestBody FileRequest request) {
        return ResponseEntity.ok(fileService.updateFile(parseUuidId(id), request));
    }

    @Operation(summary = "Удалить файл", description = "Только ADMIN. Требуется JWT.")
    @ApiResponse(responseCode = "204", description = "Файл успешно удалён")
    @ApiResponse(responseCode = "401", description = "Не аутентифицирован")
    @ApiResponse(responseCode = "403", description = "Недостаточно прав")
    @ApiResponse(responseCode = "404", description = "Файл не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка на сервере",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        fileService.deleteFileById(parseUuidId(id));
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

