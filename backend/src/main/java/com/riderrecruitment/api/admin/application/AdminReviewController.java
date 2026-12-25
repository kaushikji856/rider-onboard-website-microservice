package com.riderrecruitment.api.admin.application;

import com.riderrecruitment.application.admin.AdminApplicationService;
import com.riderrecruitment.application.admin.AdminDocumentDownload;
import com.riderrecruitment.application.admin.AdminReviewService;
import jakarta.validation.Valid;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/applications")
public class AdminReviewController {

    private final AdminReviewService adminReviewService;
    private final AdminApplicationService adminApplicationService;

    public AdminReviewController(
            AdminReviewService adminReviewService,
            AdminApplicationService adminApplicationService
    ) {
        this.adminReviewService = adminReviewService;
        this.adminApplicationService = adminApplicationService;
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminApplicationDetailsResponse> changeStatus(
            @PathVariable UUID id,
            @Valid @RequestBody AdminStatusChangeRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        adminReviewService.changeStatus(id, request.getStatus(), request.getVersion(), adminId(jwt));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminApplicationService.getApplication(id));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<AdminStatusHistoryResponse>> history(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminReviewService.history(id));
    }

    @GetMapping("/{id}/notes")
    public ResponseEntity<List<AdminNoteResponse>> notes(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminReviewService.listNotes(id, adminId(jwt)));
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<AdminNoteResponse> createNote(
            @PathVariable UUID id,
            @Valid @RequestBody AdminNoteRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(adminReviewService.createNote(id, adminId(jwt), request.getNote()));
    }

    @PatchMapping("/{id}/notes/{noteId}")
    public ResponseEntity<AdminNoteResponse> updateNote(
            @PathVariable UUID id,
            @PathVariable UUID noteId,
            @Valid @RequestBody AdminNoteRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminReviewService.updateNote(id, noteId, adminId(jwt), request.getNote()));
    }

    @DeleteMapping("/{id}/notes/{noteId}")
    public ResponseEntity<Void> deleteNote(
            @PathVariable UUID id,
            @PathVariable UUID noteId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        adminReviewService.deleteNote(id, noteId, adminId(jwt));
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    @GetMapping("/{id}/documents/{documentId}/download")
    public ResponseEntity<InputStreamResource> download(
            @PathVariable UUID id,
            @PathVariable UUID documentId
    ) {
        AdminDocumentDownload download = adminReviewService.downloadDocument(id, documentId);
        String safeFilename = sanitizeFilename(download.originalFilename());
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(safeFilename, StandardCharsets.UTF_8)
                .build();
        MediaType mediaType = parseMediaType(download.contentType());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(mediaType)
                .contentLength(download.fileSize())
                .body(new InputStreamResource(download.content()));
    }

    private UUID adminId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private String sanitizeFilename(String originalFilename) {
        String cleaned = originalFilename == null ? "document" : originalFilename.replaceAll("[\\\\/\\r\\n\"]", "_");
        return cleaned.isBlank() ? "document" : cleaned;
    }

    private MediaType parseMediaType(String contentType) {
        try {
            return MediaType.parseMediaType(contentType);
        } catch (RuntimeException exception) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
