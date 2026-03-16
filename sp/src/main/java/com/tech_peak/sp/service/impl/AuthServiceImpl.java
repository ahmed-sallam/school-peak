package com.tech_peak.sp.service.impl;

import com.tech_peak.sp.dto.auth.AuthResponse;
import com.tech_peak.sp.dto.auth.LoginRequest;
import com.tech_peak.sp.dto.auth.OtpVerifyRequest;
import com.tech_peak.sp.entity.SuperAdminUser;
import com.tech_peak.sp.exception.ApiException;
import com.tech_peak.sp.repository.SuperAdminUserRepository;
import com.tech_peak.sp.security.CustomUserDetailsService;
import com.tech_peak.sp.security.JwtTokenProvider;
import com.tech_peak.sp.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SuperAdminUserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;

    @Value("${app.jwt.expiration}")
    private Long jwtExpiration;

    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();
    private final Map<String, Instant> otpExpiry = new ConcurrentHashMap<>();
    private static final long OTP_VALIDITY_MINUTES = 5;

    @Override
    public void sendOtp(LoginRequest request) {
        SuperAdminUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> ApiException.notFound("User not found with email: " + request.getEmail()));

        if (!user.getIsActive()) {
            throw ApiException.forbidden("User account is disabled");
        }

        String otp = generateOtp();
        otpStorage.put(request.getEmail(), otp);
        otpExpiry.put(request.getEmail(), Instant.now().plusSeconds(OTP_VALIDITY_MINUTES * 60));

        log.info("OTP for {}: {}", request.getEmail(), otp);
    }

    @Override
    public AuthResponse verifyOtp(OtpVerifyRequest request) {
        SuperAdminUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> ApiException.notFound("User not found with email: " + request.getEmail()));

        String storedOtp = otpStorage.get(request.getEmail());
        Instant expiry = otpExpiry.get(request.getEmail());

        if (storedOtp == null || expiry == null) {
            throw ApiException.badRequest("OTP expired or not found. Please request a new OTP.");
        }

        if (Instant.now().isAfter(expiry)) {
            otpStorage.remove(request.getEmail());
            otpExpiry.remove(request.getEmail());
            throw ApiException.badRequest("OTP has expired. Please request a new OTP.");
        }

        if (!storedOtp.equals(request.getOtp())) {
            throw ApiException.unauthorized("Invalid OTP");
        }

        if (user.getMfaEnabled() != null && user.getMfaEnabled() && 
            (request.getMfaCode() == null || request.getMfaCode().isEmpty())) {
            otpStorage.remove(request.getEmail());
            otpExpiry.remove(request.getEmail());
            
            return AuthResponse.builder()
                    .requiresMfa(true)
                    .build();
        }

        otpStorage.remove(request.getEmail());
        otpExpiry.remove(request.getEmail());

        return generateAuthResponse(user);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw ApiException.unauthorized("Invalid refresh token");
        }

        String email = jwtTokenProvider.extractUsername(refreshToken);
        SuperAdminUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        
        if (!jwtTokenProvider.validateToken(refreshToken, userDetails)) {
            throw ApiException.unauthorized("Invalid refresh token");
        }

        return generateAuthResponse(user);
    }

    @Override
    public void logout(String email) {
        otpStorage.remove(email);
        otpExpiry.remove(email);
    }

    private AuthResponse generateAuthResponse(SuperAdminUser user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        
        String accessToken = jwtTokenProvider.generateToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);

        user.setLastLogin(Instant.now());
        userRepository.save(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .requiresMfa(false)
                .user(AuthResponse.UserInfo.builder()
                        .id(user.getId().toString())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .role(user.getRole().name())
                        .build())
                .build();
    }

    private String generateOtp() {
        return String.format("%06d", (int) (Math.random() * 1000000));
    }
}
