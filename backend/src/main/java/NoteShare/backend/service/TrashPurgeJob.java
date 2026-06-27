package NoteShare.backend.service;

import NoteShare.backend.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrashPurgeJob {

    private static final int RETENTION_DAYS = 30;

    private final NoteRepository noteRepository;

    @Transactional
    @Scheduled(cron = "0 0 3 * * *")
    public void purgeOldTrash() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(RETENTION_DAYS);
        int removed = noteRepository.deletePermanentlyOlderThan(cutoff);
        if (removed > 0) {
            log.info("Trash purge: {} notas removidas permanentemente (cutoff {})", removed, cutoff);
        }
    }
}
