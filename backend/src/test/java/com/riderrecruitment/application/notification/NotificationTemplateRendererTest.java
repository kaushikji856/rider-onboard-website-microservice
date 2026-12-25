package com.riderrecruitment.application.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.domain.notification.NotificationEventType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationTemplateRendererTest {

    private final NotificationTemplateRenderer renderer = new NotificationTemplateRenderer(new ObjectMapper());

    @Test
    void rendersEnglishAndArabicApprovalTemplatesWithoutTranslatingNames() {
        String payload = """
                {"applicationReference":"RR-20261225-TESTREF1","applicantName":"Amina Rahman","status":"APPROVED","previousStatus":"SHORTLISTED"}
                """;

        NotificationTemplateRenderer.RenderedEmail english = renderer.render(
                NotificationEventType.APPLICATION_APPROVED,
                "en",
                payload
        );
        NotificationTemplateRenderer.RenderedEmail arabic = renderer.render(
                NotificationEventType.APPLICATION_APPROVED,
                "ar",
                payload
        );
        NotificationTemplateRenderer.RenderedEmail bilingual = renderer.render(
                NotificationEventType.APPLICATION_REJECTED,
                "bilingual",
                payload
        );

        assertThat(english.subject()).contains("approved");
        assertThat(english.htmlBody()).contains("Amina Rahman").contains("RR-20261225-TESTREF1").contains("dir=\"ltr\"");
        assertThat(arabic.htmlBody()).contains("Amina Rahman").contains("dir=\"rtl\"").contains("تمت الموافقة");
        assertThat(bilingual.htmlBody()).contains("dir=\"ltr\"").contains("dir=\"rtl\"");
        assertThat(english.htmlBody()).doesNotContain("storage").doesNotContain("var/documents");
    }
}
