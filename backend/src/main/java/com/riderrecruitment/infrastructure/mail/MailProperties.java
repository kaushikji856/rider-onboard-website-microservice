package com.riderrecruitment.infrastructure.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mail")
public class MailProperties {

    private boolean enabled;
    private String transport = "smtp";
    private String host = "smtp.gmail.com";
    private int port = 587;
    private String username = "";
    private String password = "";
    private String from = "";
    private String fromName = "Rider Recruitment";
    private String adminRecipient = "";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTransport() {
        return transport;
    }

    public void setTransport(String transport) {
        this.transport = transport;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getFromName() {
        return fromName;
    }

    public void setFromName(String fromName) {
        this.fromName = fromName;
    }

    public String getAdminRecipient() {
        return adminRecipient;
    }

    public void setAdminRecipient(String adminRecipient) {
        this.adminRecipient = adminRecipient;
    }

    public boolean usesMockTransport() {
        return "mock".equalsIgnoreCase(transport);
    }

    public void validateSmtpConfiguration() {
        if (!enabled || usesMockTransport()) {
            return;
        }
        if (isBlank(host) || port <= 0) {
            throw new IllegalStateException("SMTP host and port must be configured.");
        }
        if (isBlank(username) || isBlank(password)) {
            throw new IllegalStateException("SMTP credentials must be configured.");
        }
        if (isBlank(from) || !from.contains("@")) {
            throw new IllegalStateException("MAIL_FROM must be a valid sender address.");
        }
    }

    @Override
    public String toString() {
        return "MailProperties{enabled=" + enabled
                + ", transport='" + transport + '\''
                + ", host='" + host + '\''
                + ", port=" + port
                + ", usernameConfigured=" + !isBlank(username)
                + ", passwordConfigured=" + !isBlank(password)
                + ", from='" + from + '\''
                + ", fromName='" + fromName + '\''
                + '}';
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
