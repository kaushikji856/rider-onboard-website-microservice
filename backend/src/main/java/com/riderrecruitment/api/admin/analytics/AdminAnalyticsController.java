package com.riderrecruitment.api.admin.analytics;

import com.riderrecruitment.application.admin.AdminAnalyticsExportService;
import com.riderrecruitment.application.admin.AdminAnalyticsService;
import com.riderrecruitment.application.analytics.AnalyticsFilter;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/analytics")
public class AdminAnalyticsController {

    private final AdminAnalyticsService analyticsService;
    private final AdminAnalyticsExportService exportService;

    public AdminAnalyticsController(
            AdminAnalyticsService analyticsService,
            AdminAnalyticsExportService exportService
    ) {
        this.analyticsService = analyticsService;
        this.exportService = exportService;
    }

    @GetMapping("/overview")
    public ResponseEntity<AnalyticsOverviewResponse> overview(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference
    ) {
        return ok(analyticsService.overview(filter(from, to, null, status, adminId, applicationReference, null, null, null)));
    }

    @GetMapping("/trends")
    public ResponseEntity<AnalyticsTrendsResponse> trends(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String granularity,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference
    ) {
        return ok(analyticsService.trends(filter(from, to, granularity, status, adminId, applicationReference, null, null, null)));
    }

    @GetMapping("/funnel")
    public ResponseEntity<AnalyticsFunnelResponse> funnel(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference
    ) {
        return ok(analyticsService.funnel(filter(from, to, null, status, adminId, applicationReference, null, null, null)));
    }

    @GetMapping("/status")
    public ResponseEntity<AnalyticsStatusResponse> status(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference
    ) {
        return ok(analyticsService.status(filter(from, to, null, status, adminId, applicationReference, null, null, null)));
    }

    @GetMapping("/processing")
    public ResponseEntity<AnalyticsProcessingResponse> processing(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference
    ) {
        return ok(analyticsService.processing(filter(from, to, null, status, adminId, applicationReference, null, null, null)));
    }

    @GetMapping("/admin-performance")
    public ResponseEntity<AdminPerformancePageResponse> adminPerformance(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return ok(analyticsService.adminPerformance(
                filter(from, to, null, status, adminId, applicationReference, page, size, null)
        ));
    }

    @GetMapping("/administrators")
    public ResponseEntity<List<AnalyticsAdministratorResponse>> administrators() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(analyticsService.administrators());
    }

    @GetMapping("/applications")
    public ResponseEntity<AnalyticsApplicationPageResponse> applications(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return ok(analyticsService.applications(
                filter(from, to, null, status, adminId, applicationReference, page, size, null)
        ));
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String granularity,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference,
            @RequestParam(required = false) String lang
    ) {
        AnalyticsFilter filter = filter(from, to, granularity, status, adminId, applicationReference, null, null, lang);
        return file(
                exportService.excel(filter),
                "rider-recruitment-analytics.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String granularity,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String adminId,
            @RequestParam(required = false) String applicationReference,
            @RequestParam(required = false) String lang
    ) {
        AnalyticsFilter filter = filter(from, to, granularity, status, adminId, applicationReference, null, null, lang);
        return file(exportService.pdf(filter), "rider-recruitment-analytics.pdf", MediaType.APPLICATION_PDF_VALUE);
    }

    private AnalyticsFilter filter(
            String from,
            String to,
            String granularity,
            String status,
            String adminId,
            String applicationReference,
            Integer page,
            Integer size,
            String lang
    ) {
        return analyticsService.parseFilter(from, to, granularity, status, adminId, applicationReference, page, size, lang);
    }

    private <T> ResponseEntity<T> ok(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }

    private ResponseEntity<byte[]> file(byte[] content, String filename, String contentType) {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(content.length)
                .body(content);
    }
}
