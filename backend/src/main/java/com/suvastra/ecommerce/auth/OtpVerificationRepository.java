package com.suvastra.ecommerce.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findTopByTargetAndOtpTypeAndUsedFalseOrderByCreatedAtDesc(String target, OtpType otpType);
}
