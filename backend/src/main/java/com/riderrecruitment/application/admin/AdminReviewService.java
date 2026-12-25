package com.riderrecruitment.application.admin;

import com.riderrecruitment.api.admin.application.AdminNoteResponse;
import com.riderrecruitment.api.admin.application.AdminStatusHistoryResponse;
import com.riderrecruitment.application.exception.ApplicationConflictException;
import com.riderrecruitment.application.exception.ApplicationNoteAccessException;
import com.riderrecruitment.application.exception.ApplicationNoteNotFoundException;
import com.riderrecruitment.application.exception.ApplicationNotFoundException;
import com.riderrecruitment.application.exception.DocumentNotFoundException;
import com.riderrecruitment.application.exception.InvalidStatusTransitionException;
import com.riderrecruitment.application.notification.NotificationOutboxService;
import com.riderrecruitment.application.storage.DocumentStorage;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.ApplicationStatusTransitions;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationNoteEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationStatusHistoryEntity;
import com.riderrecruitment.infrastructure.persistence.entity.DocumentEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationNoteRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationStatusHistoryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AdminReviewService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final ApplicationNoteRepository noteRepository;
    private final DocumentRepository documentRepository;
    private final AdminUserRepository adminUserRepository;
    private final DocumentStorage documentStorage;
    private final NotificationOutboxService notificationOutboxService;
    private final Clock clock;

    public AdminReviewService(
            ApplicationRepository applicationRepository,
            ApplicationStatusHistoryRepository historyRepository,
            ApplicationNoteRepository noteRepository,
            DocumentRepository documentRepository,
            AdminUserRepository adminUserRepository,
            DocumentStorage documentStorage,
            NotificationOutboxService notificationOutboxService,
            Clock clock
    ) {
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.noteRepository = noteRepository;
        this.documentRepository = documentRepository;
        this.adminUserRepository = adminUserRepository;
        this.documentStorage = documentStorage;
        this.notificationOutboxService = notificationOutboxService;
        this.clock = clock;
    }

    @Transactional
    public void changeStatus(UUID applicationId, ApplicationStatus nextStatus, long expectedVersion, UUID adminId) {
        ApplicationEntity application = applicationRepository.findById(applicationId)
                .orElseThrow(ApplicationNotFoundException::new);
        if (application.getVersion() != expectedVersion) {
            throw new ApplicationConflictException();
        }
        ApplicationStatus current = application.getApplicationStatus();
        if (!ApplicationStatusTransitions.isAllowed(current, nextStatus)) {
            throw new InvalidStatusTransitionException();
        }

        AdminUserEntity admin = requireAdmin(adminId);
        Instant now = clock.instant();
        application.changeStatus(nextStatus, now);
        ApplicationStatusHistoryEntity history = historyRepository.save(new ApplicationStatusHistoryEntity(
                UUID.randomUUID(),
                application,
                current,
                nextStatus,
                now,
                admin
        ));
        try {
            applicationRepository.saveAndFlush(application);
        } catch (ObjectOptimisticLockingFailureException exception) {
            throw new ApplicationConflictException();
        }
        notificationOutboxService.enqueueStatusChange(application, current, nextStatus, history.getId());
    }

    @Transactional(readOnly = true)
    public List<AdminStatusHistoryResponse> history(UUID applicationId) {
        requireApplication(applicationId);
        return historyRepository.findByApplication_IdOrderByChangedAtAsc(applicationId).stream()
                .map(this::toHistory)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminNoteResponse> listNotes(UUID applicationId, UUID adminId) {
        requireApplication(applicationId);
        return noteRepository.findByApplication_IdOrderByCreatedAtAsc(applicationId).stream()
                .map(note -> toNote(note, adminId))
                .toList();
    }

    @Transactional
    public AdminNoteResponse createNote(UUID applicationId, UUID adminId, String noteText) {
        ApplicationEntity application = requireApplication(applicationId);
        AdminUserEntity admin = requireAdmin(adminId);
        Instant now = clock.instant();
        ApplicationNoteEntity note = noteRepository.save(new ApplicationNoteEntity(
                UUID.randomUUID(),
                application,
                admin,
                noteText.trim(),
                now,
                now
        ));
        return toNote(note, adminId);
    }

    @Transactional
    public AdminNoteResponse updateNote(UUID applicationId, UUID noteId, UUID adminId, String noteText) {
        ApplicationNoteEntity note = requireOwnedNote(applicationId, noteId, adminId);
        note.updateNote(noteText.trim(), clock.instant());
        return toNote(note, adminId);
    }

    @Transactional
    public void deleteNote(UUID applicationId, UUID noteId, UUID adminId) {
        ApplicationNoteEntity note = requireOwnedNote(applicationId, noteId, adminId);
        noteRepository.delete(note);
    }

    @Transactional(readOnly = true)
    public AdminDocumentDownload downloadDocument(UUID applicationId, UUID documentId) {
        requireApplication(applicationId);
        DocumentEntity document = documentRepository.findByIdAndApplication_Id(documentId, applicationId)
                .orElseThrow(DocumentNotFoundException::new);
        try {
            InputStream content = documentStorage.open(document.getStorageKey());
            return new AdminDocumentDownload(
                    document.getOriginalFilename(),
                    document.getContentType(),
                    document.getFileSize(),
                    content
            );
        } catch (IllegalArgumentException exception) {
            throw new DocumentNotFoundException();
        }
    }

    private ApplicationEntity requireApplication(UUID applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(ApplicationNotFoundException::new);
    }

    private AdminUserEntity requireAdmin(UUID adminId) {
        return adminUserRepository.findById(adminId)
                .orElseThrow(ApplicationNotFoundException::new);
    }

    private ApplicationNoteEntity requireOwnedNote(UUID applicationId, UUID noteId, UUID adminId) {
        ApplicationNoteEntity note = noteRepository.findByIdAndApplication_Id(noteId, applicationId)
                .orElseThrow(ApplicationNoteNotFoundException::new);
        if (!note.getAdminUser().getId().equals(adminId)) {
            throw new ApplicationNoteAccessException();
        }
        return note;
    }

    private AdminStatusHistoryResponse toHistory(ApplicationStatusHistoryEntity history) {
        AdminUserEntity admin = history.getChangedByAdmin();
        return new AdminStatusHistoryResponse(
                history.getId(),
                history.getPreviousStatus(),
                history.getNewStatus(),
                admin == null ? null : admin.getFullName(),
                admin == null ? null : admin.getEmail(),
                history.getChangedAt()
        );
    }

    private AdminNoteResponse toNote(ApplicationNoteEntity note, UUID adminId) {
        return new AdminNoteResponse(
                note.getId(),
                note.getNote(),
                note.getAdminUser().getId(),
                note.getAdminUser().getFullName(),
                note.getCreatedAt(),
                note.getUpdatedAt(),
                note.getAdminUser().getId().equals(adminId)
        );
    }
}
