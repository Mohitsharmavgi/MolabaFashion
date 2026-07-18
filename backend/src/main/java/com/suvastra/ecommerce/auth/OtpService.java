package com.suvastra.ecommerce.auth;

import com.suvastra.ecommerce.common.exception.BadRequestException;
import com.suvastra.ecommerce.email.EmailService;
import com.suvastra.ecommerce.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final OtpVerificationRepository otpVerificationRepository;
    private final OtpProperties otpProperties;
    private final EmailService emailService;

    @Transactional
    public void generateAndSend(String target, OtpType type, User user) {
        String code = "%06d".formatted(RANDOM.nextInt(1_000_000));

        OtpVerification otp = OtpVerification.builder()
                .user(user)
                .otpCode(code)
                .otpType(type)
                .target(target)
                .expiresAt(LocalDateTime.now().plusMinutes(otpProperties.getExpirationMinutes()))
                .build();
        otpVerificationRepository.save(otp);

        String firstName = user != null ? user.getFirstName() : "there";
        String templateCode = type == OtpType.PASSWORD_RESET ? "PASSWORD_RESET" : "OTP_VERIFICATION";

        if (target.contains("@")) {
            emailService.sendTemplatedEmail(templateCode, target, Map.of("firstName", firstName, "otp", code));
        } else {
            log.info("[DEV] SMS OTP for {} ({}): {} — SMS gateway not configured, logging only", target, type, code);
        }
    }

    @Transactional
    public void verify(String target, OtpType type, String code) {
        OtpVerification otp = otpVerificationRepository
                .findTopByTargetAndOtpTypeAndUsedFalseOrderByCreatedAtDesc(target, type)
                .orElseThrow(() -> new BadRequestException("No pending OTP found for this request. Please request a new one."));

        if (otp.isExpired()) {
            throw new BadRequestException("OTP has expired. Please request a new one.");
        }
        if (otp.getAttempts() >= otpProperties.getMaxAttempts()) {
            throw new BadRequestException("Maximum verification attempts exceeded. Please request a new OTP.");
        }
        if (!otp.getOtpCode().equals(code)) {
            otp.setAttempts(otp.getAttempts() + 1);
            otpVerificationRepository.save(otp);
            throw new BadRequestException("Invalid OTP code");
        }

        otp.setUsed(true);
        otpVerificationRepository.save(otp);
    }
}
