package com.riderrecruitment.api.application;

import com.riderrecruitment.application.otp.MobileOtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/applications/mobile-otp")
public class MobileOtpController {

    private final MobileOtpService mobileOtpService;

    public MobileOtpController(MobileOtpService mobileOtpService) {
        this.mobileOtpService = mobileOtpService;
    }

    @PostMapping
    public ResponseEntity<Void> send(@RequestBody MobileOtpSendRequest request) {
        mobileOtpService.send(request.getCountryCode(), request.getMobileNumber(), request.getPreferredLanguage());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify")
    public MobileOtpVerifyResponse verify(@RequestBody MobileOtpVerifyRequest request) {
        MobileOtpService.VerifiedMobile verified = mobileOtpService.verify(
                request.getCountryCode(),
                request.getMobileNumber(),
                request.getOtp()
        );
        return new MobileOtpVerifyResponse(verified.verificationToken(), verified.expiresAt());
    }
}
