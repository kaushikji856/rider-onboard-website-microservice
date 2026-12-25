package com.riderrecruitment.application.admin;

import com.riderrecruitment.api.admin.analytics.AdminPerformanceItemResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsFunnelResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsOverviewResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsProcessingResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsStatusResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsTrendsResponse;
import com.riderrecruitment.api.admin.analytics.FunnelStageResponse;
import com.riderrecruitment.api.admin.analytics.StatusCountResponse;
import com.riderrecruitment.api.admin.analytics.TrendPointResponse;
import com.riderrecruitment.application.analytics.AnalyticsFilter;
import com.riderrecruitment.infrastructure.persistence.repository.AnalyticsQueryRepository.ApplicationAnalyticsRow;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class AdminAnalyticsExportService {

    public static final int MAX_EXPORT_ROWS = 5000;
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'")
            .withZone(ZoneOffset.UTC);

    private final AdminAnalyticsService analyticsService;
    private final Clock clock;

    public AdminAnalyticsExportService(AdminAnalyticsService analyticsService, Clock clock) {
        this.analyticsService = analyticsService;
        this.clock = clock;
    }

    public byte[] excel(AnalyticsFilter filter) {
        AnalyticsOverviewResponse overview = analyticsService.overview(filter);
        AnalyticsTrendsResponse trends = analyticsService.trends(filter);
        AnalyticsFunnelResponse funnel = analyticsService.funnel(filter);
        AnalyticsStatusResponse status = analyticsService.status(filter);
        AnalyticsProcessingResponse processing = analyticsService.processing(filter);
        List<AdminPerformanceItemResponse> performance = analyticsService.adminPerformance(withExportPage(filter)).content();
        List<ApplicationAnalyticsRow> rows = analyticsService.exportRows(filter, MAX_EXPORT_ROWS);
        Labels labels = Labels.of(filter.language());

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            CreationHelper helper = workbook.getCreationHelper();
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(helper.createDataFormat().getFormat("yyyy-mm-dd hh:mm"));
            CellStyle numberStyle = workbook.createCellStyle();
            numberStyle.setDataFormat(helper.createDataFormat().getFormat("0.00"));

            Sheet summary = workbook.createSheet(labels.summarySheet);
            int rowIndex = 0;
            rowIndex = writePair(summary, rowIndex, labels.reportTitle, labels.reportTitleValue, headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.period, overview.period().from() + " - " + overview.period().to(), headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.generatedAt, TIMESTAMP.format(clock.instant()), headerStyle);
            rowIndex++;
            rowIndex = writePair(summary, rowIndex, labels.totalApplications, overview.totalApplications(), headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.submittedInPeriod, overview.submittedInPeriod(), headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.submitted, overview.submitted(), headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.underReview, overview.underReview(), headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.shortlisted, overview.shortlisted(), headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.approved, overview.approved(), headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.rejected, overview.rejected(), headerStyle);
            rowIndex = writePair(summary, rowIndex, labels.pending, overview.pending(), headerStyle);
            rowIndex++;
            rowIndex = writePair(summary, rowIndex, labels.averageDecisionHours, processing.submissionToDecision().averageHours(), headerStyle, numberStyle);
            rowIndex = writePair(summary, rowIndex, labels.medianDecisionHours, processing.submissionToDecision().medianHours(), headerStyle, numberStyle);
            summary.autoSizeColumn(0);
            summary.autoSizeColumn(1);

            Sheet applications = workbook.createSheet(labels.applicationsSheet);
            Row header = applications.createRow(0);
            String[] columns = {
                    labels.reference, labels.submittedAt, labels.currentStatus,
                    labels.firstReviewedAt, labels.shortlistedAt, labels.decidedAt, labels.hoursToDecision
            };
            for (int i = 0; i < columns.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }
            int applicationRow = 1;
            for (ApplicationAnalyticsRow item : rows) {
                Row row = applications.createRow(applicationRow++);
                writeSafe(row, 0, item.applicationReference());
                writeInstant(row, 1, item.submittedAt(), dateStyle);
                writeSafe(row, 2, item.currentStatus());
                writeInstant(row, 3, item.firstReviewedAt(), dateStyle);
                writeInstant(row, 4, item.shortlistedAt(), dateStyle);
                writeInstant(row, 5, item.decidedAt(), dateStyle);
                if (item.hoursToDecision() != null) {
                    Cell cell = row.createCell(6);
                    cell.setCellValue(item.hoursToDecision());
                    cell.setCellStyle(numberStyle);
                }
            }
            for (int i = 0; i < columns.length; i++) {
                applications.autoSizeColumn(i);
            }

            Sheet trendSheet = workbook.createSheet(labels.trendsSheet);
            Row trendHeader = trendSheet.createRow(0);
            writeHeader(trendHeader, 0, labels.bucket, headerStyle);
            writeHeader(trendHeader, 1, labels.count, headerStyle);
            int trendRow = 1;
            for (TrendPointResponse point : trends.current()) {
                Row row = trendSheet.createRow(trendRow++);
                writeSafe(row, 0, point.bucketStart());
                row.createCell(1).setCellValue(point.count());
            }

            Sheet funnelSheet = workbook.createSheet(labels.funnelSheet);
            Row funnelHeader = funnelSheet.createRow(0);
            writeHeader(funnelHeader, 0, labels.stage, headerStyle);
            writeHeader(funnelHeader, 1, labels.reached, headerStyle);
            writeHeader(funnelHeader, 2, labels.conversion, headerStyle);
            writeHeader(funnelHeader, 3, labels.dropOff, headerStyle);
            int funnelRow = 1;
            for (FunnelStageResponse stage : funnel.stages()) {
                Row row = funnelSheet.createRow(funnelRow++);
                writeSafe(row, 0, stage.stage());
                row.createCell(1).setCellValue(stage.reachedCount());
                if (stage.conversionFromPreviousPercent() != null) {
                    row.createCell(2).setCellValue(stage.conversionFromPreviousPercent());
                }
                if (stage.dropOffFromPreviousPercent() != null) {
                    row.createCell(3).setCellValue(stage.dropOffFromPreviousPercent());
                }
            }

            Sheet statusSheet = workbook.createSheet(labels.statusSheet);
            Row statusHeader = statusSheet.createRow(0);
            writeHeader(statusHeader, 0, labels.currentStatus, headerStyle);
            writeHeader(statusHeader, 1, labels.count, headerStyle);
            writeHeader(statusHeader, 2, labels.percentage, headerStyle);
            int statusRow = 1;
            for (StatusCountResponse item : status.currentDistribution()) {
                Row row = statusSheet.createRow(statusRow++);
                writeSafe(row, 0, item.status());
                row.createCell(1).setCellValue(item.count());
                row.createCell(2).setCellValue(item.percentage());
            }

            Sheet adminSheet = workbook.createSheet(labels.adminSheet);
            Row adminHeader = adminSheet.createRow(0);
            writeHeader(adminHeader, 0, labels.administrator, headerStyle);
            writeHeader(adminHeader, 1, labels.processed, headerStyle);
            writeHeader(adminHeader, 2, labels.statusChanges, headerStyle);
            writeHeader(adminHeader, 3, labels.reviewed, headerStyle);
            writeHeader(adminHeader, 4, labels.averageDecisionHours, headerStyle);
            int adminRow = 1;
            for (AdminPerformanceItemResponse item : performance) {
                Row row = adminSheet.createRow(adminRow++);
                writeSafe(row, 0, item.adminName());
                row.createCell(1).setCellValue(item.applicationsProcessed());
                row.createCell(2).setCellValue(item.statusChanges());
                row.createCell(3).setCellValue(item.applicationsReviewed());
                if (item.averageDecisionHours() != null) {
                    row.createCell(4).setCellValue(item.averageDecisionHours());
                }
            }

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to generate the Excel report.", exception);
        }
    }

    public byte[] pdf(AnalyticsFilter filter) {
        AnalyticsOverviewResponse overview = analyticsService.overview(filter);
        AnalyticsTrendsResponse trends = analyticsService.trends(filter);
        AnalyticsFunnelResponse funnel = analyticsService.funnel(filter);
        AnalyticsStatusResponse status = analyticsService.status(filter);
        Labels labels = Labels.of(filter.language());
        boolean arabic = "ar".equals(filter.language());

        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDType0Font latinFont = loadFont(document, false);
            PDType0Font arabicFont = loadFont(document, true);
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = 800;
                y = writePdfLine(content, latinFont, arabicFont, 16, 50, y, labels.reportTitleValue, arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.period + ": " + overview.period().from() + " - " + overview.period().to(), arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.generatedAt + ": " + TIMESTAMP.format(clock.instant()), arabic);
                y -= 10;
                y = writePdfLine(content, latinFont, arabicFont, 13, 50, y, labels.kpiOverview, arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.totalApplications + ": " + overview.totalApplications(), arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.submittedInPeriod + ": " + overview.submittedInPeriod(), arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.submitted + ": " + overview.submitted(), arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.underReview + ": " + overview.underReview(), arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.shortlisted + ": " + overview.shortlisted(), arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.approved + ": " + overview.approved(), arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.rejected + ": " + overview.rejected(), arabic);
                y = writePdfLine(content, latinFont, arabicFont, 11, 50, y, labels.pending + ": " + overview.pending(), arabic);
                y -= 10;
                y = writePdfLine(content, latinFont, arabicFont, 13, 50, y, labels.trendTitle, arabic);
                for (TrendPointResponse point : trends.current()) {
                    if (y < 60) {
                        break;
                    }
                    y = writePdfLine(content, latinFont, arabicFont, 10, 50, y, point.bucketStart() + "  " + point.count(), arabic);
                }
                y -= 8;
                y = writePdfLine(content, latinFont, arabicFont, 13, 50, y, labels.funnelTitle, arabic);
                for (FunnelStageResponse stage : funnel.stages()) {
                    y = writePdfLine(content, latinFont, arabicFont, 10, 50, y, stage.stage() + "  " + stage.reachedCount(), arabic);
                }
                y = writePdfLine(content, latinFont, arabicFont, 10, 50, y, labels.rejected + "  " + funnel.rejectedCount(), arabic);
                y -= 8;
                y = writePdfLine(content, latinFont, arabicFont, 13, 50, y, labels.statusTitle, arabic);
                for (StatusCountResponse item : status.currentDistribution()) {
                    y = writePdfLine(content, latinFont, arabicFont, 10, 50, y,
                            item.status() + "  " + item.count() + "  " + String.format(Locale.US, "%.1f%%", item.percentage()), arabic);
                }
            }
            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to generate the PDF report.", exception);
        }
    }

    private AnalyticsFilter withExportPage(AnalyticsFilter filter) {
        return new AnalyticsFilter(
                filter.fromDate(), filter.toDate(), filter.fromInclusive(), filter.toExclusive(),
                filter.previousFromDate(), filter.previousToDate(), filter.previousFromInclusive(), filter.previousToExclusive(),
                filter.granularity(), filter.status(), filter.adminId(), filter.applicationReference(),
                0, 50, filter.language()
        );
    }

    private PDType0Font loadFont(PDDocument document, boolean arabic) throws IOException {
        String path = arabic ? "/fonts/NotoSansArabic-Regular.ttf" : "/fonts/NotoSans-Regular.ttf";
        try (InputStream input = AdminAnalyticsExportService.class.getResourceAsStream(path)) {
            if (input != null) {
                return PDType0Font.load(document, input, true);
            }
        }
        throw new IOException("Report font is missing: " + path);
    }

    private float writePdfLine(
            PDPageContentStream content,
            PDType0Font latinFont,
            PDType0Font arabicFont,
            float size,
            float x,
            float y,
            String text,
            boolean arabic
    ) throws IOException {
        String prepared = sanitizePdf(ArabicPdfText.prepare(text, arabic));
        content.beginText();
        content.newLineAtOffset(x, y);
        boolean currentArabic = false;
        StringBuilder run = new StringBuilder();
        for (int i = 0; i < prepared.length(); i++) {
            char character = prepared.charAt(i);
            boolean arabicChar = character >= 0x0600 && character <= 0x06FF
                    || character >= 0xFE70 && character <= 0xFEFF;
            if (run.length() > 0 && arabicChar != currentArabic) {
                content.setFont(currentArabic ? arabicFont : latinFont, size);
                content.showText(run.toString());
                run.setLength(0);
            }
            currentArabic = arabicChar;
            run.append(character);
        }
        if (run.length() > 0) {
            content.setFont(currentArabic ? arabicFont : latinFont, size);
            content.showText(run.toString());
        }
        content.endText();
        return y - (size + 6);
    }

    private String sanitizePdf(String text) {
        return text == null ? "" : text.replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }

    private int writePair(Sheet sheet, int rowIndex, String label, Object value, CellStyle headerStyle) {
        return writePair(sheet, rowIndex, label, value, headerStyle, null);
    }

    private int writePair(Sheet sheet, int rowIndex, String label, Object value, CellStyle headerStyle, CellStyle valueStyle) {
        Row row = sheet.createRow(rowIndex);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(headerStyle);
        Cell valueCell = row.createCell(1);
        if (value instanceof Number number) {
            valueCell.setCellValue(number.doubleValue());
        } else if (value != null) {
            valueCell.setCellValue(sanitizeSpreadsheet(value.toString()));
        }
        if (valueStyle != null) {
            valueCell.setCellStyle(valueStyle);
        }
        return rowIndex + 1;
    }

    private void writeHeader(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void writeSafe(Row row, int column, String value) {
        row.createCell(column).setCellValue(sanitizeSpreadsheet(value));
    }

    private void writeInstant(Row row, int column, Instant value, CellStyle dateStyle) {
        if (value == null) {
            return;
        }
        Cell cell = row.createCell(column);
        cell.setCellValue(java.util.Date.from(value));
        cell.setCellStyle(dateStyle);
    }

    public static String sanitizeSpreadsheet(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        char first = value.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
            return "'" + value;
        }
        return value;
    }

    private record Labels(
            String summarySheet,
            String applicationsSheet,
            String trendsSheet,
            String funnelSheet,
            String statusSheet,
            String adminSheet,
            String reportTitle,
            String reportTitleValue,
            String period,
            String generatedAt,
            String totalApplications,
            String submittedInPeriod,
            String submitted,
            String underReview,
            String shortlisted,
            String approved,
            String rejected,
            String pending,
            String averageDecisionHours,
            String medianDecisionHours,
            String reference,
            String submittedAt,
            String currentStatus,
            String firstReviewedAt,
            String shortlistedAt,
            String decidedAt,
            String hoursToDecision,
            String bucket,
            String count,
            String stage,
            String reached,
            String conversion,
            String dropOff,
            String percentage,
            String administrator,
            String processed,
            String statusChanges,
            String reviewed,
            String kpiOverview,
            String trendTitle,
            String funnelTitle,
            String statusTitle
    ) {
        static Labels of(String language) {
            if ("ar".equals(language)) {
                return new Labels(
                        "الملخص", "الطلبات", "الاتجاهات", "مسار التوظيف", "الحالات", "أداء المسؤولين",
                        "التقرير", "تقرير التوظيف المتقدم", "الفترة", "وقت الإنشاء",
                        "إجمالي الطلبات", "الطلبات في الفترة", "مقدمة", "قيد المراجعة", "القائمة المختصرة",
                        "مقبولة", "مرفوضة", "قيد الانتظار", "متوسط ساعات القرار", "وسيط ساعات القرار",
                        "مرجع الطلب", "تاريخ التقديم", "الحالة الحالية", "أول مراجعة", "تاريخ القائمة المختصرة",
                        "تاريخ القرار", "ساعات حتى القرار", "الفترة", "العدد", "المرحلة", "الواصلون",
                        "نسبة التحويل", "نسبة التسرب", "النسبة", "المسؤول", "الطلبات المعالجة",
                        "تغييرات الحالة", "الطلبات المراجعة", "مؤشرات الأداء", "اتجاه التقديم",
                        "مسار التوظيف", "توزيع الحالات الحالية"
                );
            }
            return new Labels(
                    "Summary", "Applications", "Trends", "Funnel", "Status", "Administrators",
                    "Report", "Advanced recruitment report", "Period", "Generated at",
                    "Total applications", "Submitted in period", "Submitted", "Under review", "Shortlisted",
                    "Approved", "Rejected", "Pending", "Average decision hours", "Median decision hours",
                    "Application reference", "Submission date", "Current status", "First reviewed", "Shortlisted at",
                    "Decided at", "Hours to decision", "Bucket", "Count", "Stage", "Reached",
                    "Conversion %", "Drop-off %", "Percentage", "Administrator", "Applications processed",
                    "Status changes", "Applications reviewed", "KPI overview", "Application trend",
                    "Recruitment funnel", "Current status distribution"
            );
        }
    }
}
