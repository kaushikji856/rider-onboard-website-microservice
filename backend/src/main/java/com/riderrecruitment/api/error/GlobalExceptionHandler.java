package com.riderrecruitment.api.error;

import com.riderrecruitment.application.auth.AdminAuthenticationException;
import com.riderrecruitment.application.auth.AdminLoginLockedException;
import com.riderrecruitment.application.exception.AdminQueryException;
import com.riderrecruitment.application.exception.ApplicationConflictException;
import com.riderrecruitment.application.exception.ApplicationNoteAccessException;
import com.riderrecruitment.application.exception.ApplicationNoteNotFoundException;
import com.riderrecruitment.application.exception.ApplicationNotFoundException;
import com.riderrecruitment.application.exception.ApplicationValidationException;
import com.riderrecruitment.application.exception.DocumentNotFoundException;
import com.riderrecruitment.application.exception.InvalidStatusTransitionException;
import com.riderrecruitment.application.exception.DocumentTooLargeException;
import com.riderrecruitment.application.exception.DuplicateApplicationReferenceException;
import com.riderrecruitment.application.exception.DuplicateEnquiryReferenceException;
import com.riderrecruitment.application.exception.EnquiryNotFoundException;
import com.riderrecruitment.application.exception.EnquiryValidationException;
import com.riderrecruitment.application.exception.MobileOtpException;
import com.riderrecruitment.application.exception.UnsupportedDocumentException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AdminAuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAdminAuthentication(AdminAuthenticationException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(AdminLoginLockedException.class)
    public ResponseEntity<ApiErrorResponse> handleAdminLoginLocked(AdminLoginLockedException exception) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(AdminQueryException.class)
    public ResponseEntity<ApiErrorResponse> handleAdminQuery(AdminQueryException exception) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(ApplicationNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleApplicationNotFound(ApplicationNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidTransition(InvalidStatusTransitionException exception) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler({ApplicationConflictException.class, ObjectOptimisticLockingFailureException.class})
    public ResponseEntity<ApiErrorResponse> handleConflict(RuntimeException exception) {
        String message = exception instanceof ApplicationConflictException
                ? exception.getMessage()
                : "The application was updated by another administrator. Reload and try again.";
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiErrorResponse.of(message));
    }

    @ExceptionHandler(ApplicationNoteNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoteNotFound(ApplicationNoteNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(ApplicationNoteAccessException.class)
    public ResponseEntity<ApiErrorResponse> handleNoteAccess(ApplicationNoteAccessException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(DocumentNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleDocumentNotFound(DocumentNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(ApplicationValidationException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(ApplicationValidationException exception) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.of(exception.getMessage(), exception.getErrors()));
    }

    @ExceptionHandler(EnquiryValidationException.class)
    public ResponseEntity<ApiErrorResponse> handleEnquiryValidation(EnquiryValidationException exception) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.of(exception.getMessage(), exception.getErrors()));
    }

    @ExceptionHandler(EnquiryNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleEnquiryNotFound(EnquiryNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(DuplicateEnquiryReferenceException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateEnquiryReference(DuplicateEnquiryReferenceException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(MobileOtpException.class)
    public ResponseEntity<ApiErrorResponse> handleMobileOtp(MobileOtpException exception) {
        HttpStatus status = exception.isRateLimited() ? HttpStatus.TOO_MANY_REQUESTS : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(ApiErrorResponse.of(exception.getMessage(), exception.getErrors()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage() == null ? "The request is invalid." : error.getDefaultMessage())
                .orElse("The request is invalid.");
        return ResponseEntity.badRequest().body(ApiErrorResponse.of(message));
    }

    @ExceptionHandler(UnsupportedDocumentException.class)
    public ResponseEntity<ApiErrorResponse> handleUnsupportedDocument(UnsupportedDocumentException exception) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.of(
                exception.getMessage(),
                Map.of(exception.getFieldName(), exception.getMessage())
        ));
    }

    @ExceptionHandler(DocumentTooLargeException.class)
    public ResponseEntity<ApiErrorResponse> handleDocumentTooLarge(DocumentTooLargeException exception) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(ApiErrorResponse.of(
                exception.getMessage(),
                Map.of(exception.getFieldName(), exception.getMessage())
        ));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> handleMaxUploadSize(MaxUploadSizeExceededException exception) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(ApiErrorResponse.of(
                "Each document must be 5MB or smaller."
        ));
    }

    @ExceptionHandler(DuplicateApplicationReferenceException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateReference(DuplicateApplicationReferenceException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiErrorResponse.of(exception.getMessage()));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingPart(MissingServletRequestPartException exception) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.of(
                "The application could not be submitted because some fields are invalid.",
                Map.of(exception.getRequestPartName(), "This document is required.")
        ));
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ApiErrorResponse> handleMultipart(MultipartException exception) {
        if (exception.getCause() instanceof MaxUploadSizeExceededException
                || exception.getMessage() != null && exception.getMessage().toLowerCase().contains("size")) {
            return handleMaxUploadSize(new MaxUploadSizeExceededException(5 * 1024 * 1024));
        }
        return ResponseEntity.badRequest().body(ApiErrorResponse.of("The uploaded documents could not be processed."));
    }
}
