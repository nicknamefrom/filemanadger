package com.filemanadger.scheduler;

import com.filemanadger.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CleanupScheduler {

    private final FileService fileService;

    @Scheduled(cron = "${app.files.cleanup-cron:0 */5 * * * *}")
    public void cleanupExpiredFiles() {
        int removed = fileService.cleanupExpiredFiles();
        if (removed > 0) {
            log.info("Планировщик автоудаления: обработано {} просроченных файл(ов)", removed);
        }
    }
}
