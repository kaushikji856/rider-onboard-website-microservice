package com.riderrecruitment.api.admin.enquiry;

import com.riderrecruitment.application.admin.AdminEnquiryService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/enquiries")
public class AdminEnquiryController {

    private final AdminEnquiryService adminEnquiryService;

    public AdminEnquiryController(AdminEnquiryService adminEnquiryService) {
        this.adminEnquiryService = adminEnquiryService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AdminEnquirySummaryResponse> summary() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminEnquiryService.summary());
    }

    @GetMapping
    public ResponseEntity<AdminEnquiryPageResponse> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String serviceCategory,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminEnquiryService.list(search, status, serviceCategory, from, to, page, size, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminEnquiryDetailsResponse> details(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminEnquiryService.get(id));
    }

    @PostMapping("/{id}/replies")
    public ResponseEntity<AdminEnquiryDetailsResponse> reply(
            @PathVariable UUID id,
            @Valid @RequestBody AdminEnquiryReplyRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(adminEnquiryService.reply(id, UUID.fromString(jwt.getSubject()), request.getReply()));
    }
}
