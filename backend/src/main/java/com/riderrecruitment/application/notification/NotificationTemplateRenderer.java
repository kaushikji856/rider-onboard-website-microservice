package com.riderrecruitment.application.notification;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.domain.notification.NotificationEventType;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
public class NotificationTemplateRenderer {

    private final ObjectMapper objectMapper;

    public NotificationTemplateRenderer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public RenderedEmail render(NotificationEventType eventType, String language, String payloadJson) {
        Map<String, String> payload = readPayload(payloadJson);
        String renderingLanguage = language == null || language.isBlank() ? "bilingual" : language;
        if ("bilingual".equals(renderingLanguage)) {
            RenderedEmail english = renderSingle(eventType, "en", payload);
            RenderedEmail arabic = renderSingle(eventType, "ar", payload);
            return new RenderedEmail(
                    english.subject() + " / " + arabic.subject(),
                    english.htmlBody() + arabic.htmlBody()
            );
        }
        return renderSingle(eventType, renderingLanguage, payload);
    }

    private RenderedEmail renderSingle(NotificationEventType eventType, String language, Map<String, String> payload) {
        String template = readTemplate(eventType, language);
        String html = template
                .replace("{{applicantName}}", escape(payload.get("applicantName")))
                .replace("{{applicationReference}}", escape(payload.get("applicationReference")))
                .replace("{{statusLabel}}", escape(statusLabel(payload.get("status"), language)))
                .replace("{{previousStatusLabel}}", escape(statusLabel(payload.get("previousStatus"), language)));
        return new RenderedEmail(subject(eventType, language, payload.get("applicationReference")), html);
    }

    private String subject(NotificationEventType eventType, String language, String reference) {
        boolean arabic = "ar".equals(language);
        String safeReference = reference == null ? "" : reference;
        return switch (eventType) {
            case APPLICATION_RECEIVED_APPLICANT -> arabic
                    ? "تم استلام طلبك كسائق توصيل " + safeReference
                    : "Your rider application has been received " + safeReference;
            case APPLICATION_RECEIVED_ADMIN -> arabic
                    ? "طلب سائق جديد " + safeReference
                    : "New rider application " + safeReference;
            case APPLICATION_STATUS_CHANGED -> arabic
                    ? "تحديث حالة الطلب " + safeReference
                    : "Application status update " + safeReference;
            case APPLICATION_APPROVED -> arabic
                    ? "تمت الموافقة على طلبك " + safeReference
                    : "Your rider application was approved " + safeReference;
            case APPLICATION_REJECTED -> arabic
                    ? "تحديث بخصوص طلبك " + safeReference
                    : "Update on your rider application " + safeReference;
        };
    }

    private String statusLabel(String status, String language) {
        if (status == null || status.isBlank()) {
            return "";
        }
        boolean arabic = "ar".equals(language);
        return switch (status) {
            case "SUBMITTED" -> arabic ? "مُرسل" : "Submitted";
            case "UNDER_REVIEW" -> arabic ? "قيد المراجعة" : "Under review";
            case "SHORTLISTED" -> arabic ? "القائمة المختصرة" : "Shortlisted";
            case "APPROVED" -> arabic ? "مقبول" : "Approved";
            case "REJECTED" -> arabic ? "مرفوض" : "Rejected";
            default -> status;
        };
    }

    private Map<String, String> readPayload(String payloadJson) {
        try {
            return objectMapper.readValue(payloadJson, new TypeReference<>() {
            });
        } catch (IOException exception) {
            throw new PermanentEmailException("Notification payload could not be read.");
        }
    }

    private String readTemplate(NotificationEventType eventType, String language) {
        String path = "templates/email/" + eventType.name().toLowerCase() + "_" + language + ".html";
        try {
            return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new PermanentEmailException("Notification template is missing.");
        }
    }

    private String escape(String value) {
        return HtmlUtils.htmlEscape(value == null ? "" : value);
    }

    public record RenderedEmail(String subject, String htmlBody) {
    }
}
