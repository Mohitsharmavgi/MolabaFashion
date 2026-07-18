package com.suvastra.ecommerce.auth;

import com.suvastra.ecommerce.auth.dto.AuthResponse;
import com.suvastra.ecommerce.auth.dto.ForgotPasswordRequest;
import com.suvastra.ecommerce.auth.dto.LoginRequest;
import com.suvastra.ecommerce.auth.dto.OtpVerifyRequest;
import com.suvastra.ecommerce.auth.dto.RegisterRequest;
import com.suvastra.ecommerce.auth.dto.ResendOtpRequest;
import com.suvastra.ecommerce.auth.dto.ResetPasswordRequest;
import com.suvastra.ecommerce.auth.dto.UserSummaryResponse;
import com.suvastra.ecommerce.common.exception.BadRequestException;
import com.suvastra.ecommerce.common.exception.ConflictException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.email.EmailService;
import com.suvastra.ecommerce.security.JwtTokenProvider;
import com.suvastra.ecommerce.security.UserPrincipal;
import com.suvastra.ecommerce.user.Role;
import com.suvastra.ecommerce.user.RoleNames;
import com.suvastra.ecommerce.user.RoleRepository;
import com.suvastra.ecommerce.user.User;
import com.suvastra.ecommerce.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final OtpService otpService;
    private final EmailService emailService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ConflictException("An account with this email already exists");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new ConflictException("An account with this phone number already exists");
        }

        Role customerRole = roleRepository.findByName(RoleNames.CUSTOMER)
                .orElseThrow(() -> new IllegalStateException("CUSTOMER role is not seeded"));

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail().toLowerCase())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(customerRole)
                .active(true)
                .emailVerified(false)
                .phoneVerified(false)
                .build();
        user = userRepository.save(user);

        emailService.sendTemplatedEmail("WELCOME_EMAIL", user.getEmail(), Map.of("firstName", user.getFirstName()));
        otpService.generateAndSend(user.getEmail(), OtpType.EMAIL_VERIFICATION, user);

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        user.setFailedLoginAttempts(0);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Note: `rememberMe` only informs the frontend whether to persist the refresh token in
        // localStorage vs sessionStorage — token lifetime on the backend is constant either way.
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse refreshToken(String refreshTokenValue) {
        RefreshToken existing = refreshTokenService.validate(refreshTokenValue);
        User user = existing.getUser();
        refreshTokenService.revoke(existing);
        return buildAuthResponse(user);
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenService.findAndRevokeQuietly(refreshTokenValue);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmailIgnoreCase(request.getEmail())
                .ifPresent(user -> otpService.generateAndSend(user.getEmail(), OtpType.PASSWORD_RESET, user));
        // Always return a generic success message upstream regardless of whether the account
        // exists, to avoid leaking which emails are registered.
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        otpService.verify(request.getEmail(), OtpType.PASSWORD_RESET, request.getOtp());

        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> ResourceNotFoundException.of("User", "email", request.getEmail()));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        refreshTokenService.revokeAllForUser(user);
    }

    @Transactional
    public void verifyOtp(OtpVerifyRequest request) {
        otpService.verify(request.getTarget(), request.getType(), request.getOtp());

        if (request.getType() == OtpType.EMAIL_VERIFICATION) {
            userRepository.findByEmailIgnoreCase(request.getTarget()).ifPresent(user -> {
                user.setEmailVerified(true);
                userRepository.save(user);
            });
        } else if (request.getType() == OtpType.PHONE_VERIFICATION) {
            userRepository.findByPhone(request.getTarget()).ifPresent(user -> {
                user.setPhoneVerified(true);
                userRepository.save(user);
            });
        }
    }

    @Transactional
    public void resendOtp(ResendOtpRequest request) {
        User user = request.getTarget().contains("@")
                ? userRepository.findByEmailIgnoreCase(request.getTarget())
                        .orElseThrow(() -> ResourceNotFoundException.of("User", "email", request.getTarget()))
                : userRepository.findByPhone(request.getTarget())
                        .orElseThrow(() -> ResourceNotFoundException.of("User", "phone", request.getTarget()));

        otpService.generateAndSend(request.getTarget(), request.getType(), user);
    }

    private AuthResponse buildAuthResponse(User user) {
        UserPrincipal principal = UserPrincipal.create(user);
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        RefreshToken refreshToken = refreshTokenService.issue(user);

        UserSummaryResponse summary = UserSummaryResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().getName())
                .emailVerified(user.isEmailVerified())
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .expiresIn(jwtTokenProvider.getAccessTokenExpirySeconds())
                .user(summary)
                .build();
    }
}
