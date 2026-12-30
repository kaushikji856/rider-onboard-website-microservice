package com.riderrecruitment.infrastructure.sms;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.sms")
public class SmsProperties {

    private boolean enabled = true;
    private String transport = "log";
    private String localDirectory = "./var/sms-outbox";
    private Duration otpTtl = Duration.ofMinutes(5);
    private Duration verificationTtl = Duration.ofMinutes(30);
    private Duration resendCooldown = Duration.ofSeconds(60);
    private int maxSendsPerHour = 5;
    private int maxVerifyAttempts = 5;
    private boolean devBypassEnabled = false;
    private String devBypassCode = "000000";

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

    public String getLocalDirectory() {
        return localDirectory;
    }

    public void setLocalDirectory(String localDirectory) {
        this.localDirectory = localDirectory;
    }

    public Duration getOtpTtl() {
        return otpTtl;
    }

    public void setOtpTtl(Duration otpTtl) {
        this.otpTtl = otpTtl;
    }

    public Duration getVerificationTtl() {
        return verificationTtl;
    }

    public void setVerificationTtl(Duration verificationTtl) {
        this.verificationTtl = verificationTtl;
    }

    public Duration getResendCooldown() {
        return resendCooldown;
    }

    public void setResendCooldown(Duration resendCooldown) {
        this.resendCooldown = resendCooldown;
    }

    public int getMaxSendsPerHour() {
        return maxSendsPerHour;
    }

    public void setMaxSendsPerHour(int maxSendsPerHour) {
        this.maxSendsPerHour = maxSendsPerHour;
    }

    public int getMaxVerifyAttempts() {
        return maxVerifyAttempts;
    }

    public void setMaxVerifyAttempts(int maxVerifyAttempts) {
        this.maxVerifyAttempts = maxVerifyAttempts;
    }

    public boolean isDevBypassEnabled() {
        return devBypassEnabled;
    }

    public void setDevBypassEnabled(boolean devBypassEnabled) {
        this.devBypassEnabled = devBypassEnabled;
    }

    public String getDevBypassCode() {
        return devBypassCode;
    }

    public void setDevBypassCode(String devBypassCode) {
        this.devBypassCode = devBypassCode;
    }
}
