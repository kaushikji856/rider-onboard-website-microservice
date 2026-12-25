package com.riderrecruitment.infrastructure.mail;

import com.riderrecruitment.application.notification.EmailMessage;
import com.riderrecruitment.application.notification.EmailSender;
import com.riderrecruitment.application.notification.PermanentEmailException;
import com.riderrecruitment.application.notification.TemporaryEmailException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@ConditionalOnProperty(name = "app.mail.transport", havingValue = "smtp", matchIfMissing = true)
public class SmtpEmailSender implements EmailSender {

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;

    public SmtpEmailSender(JavaMailSender mailSender, MailProperties mailProperties) {
        this.mailSender = mailSender;
        this.mailProperties = mailProperties;
    }

    @Override
    public void send(EmailMessage message) {
        if (!mailProperties.isEnabled()) {
            throw new TemporaryEmailException("Email delivery is disabled.");
        }
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, StandardCharsets.UTF_8.name());
            helper.setFrom(new InternetAddress(mailProperties.getFrom(), mailProperties.getFromName(), StandardCharsets.UTF_8.name()));
            helper.setTo(message.recipient());
            helper.setSubject(message.subject());
            helper.setText(message.htmlBody(), true);
            mailSender.send(mimeMessage);
        } catch (MailAuthenticationException exception) {
            throw new PermanentEmailException("SMTP authentication failed.");
        } catch (MailSendException exception) {
            throw new TemporaryEmailException("SMTP delivery failed.", exception);
        } catch (Exception exception) {
            throw new TemporaryEmailException("Email delivery failed.", exception);
        }
    }
}
