package com.riderrecruitment.application.notification;

public record EmailMessage(
        String recipient,
        String subject,
        String htmlBody
) {
}
