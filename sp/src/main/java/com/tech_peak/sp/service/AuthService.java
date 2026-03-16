package com.tech_peak.sp.service;

import com.tech_peak.sp.dto.auth.AuthResponse;
import com.tech_peak.sp.dto.auth.LoginRequest;
import com.tech_peak.sp.dto.auth.OtpVerifyRequest;

public interface AuthService {

    void sendOtp(LoginRequest request);

    AuthResponse verifyOtp(OtpVerifyRequest request);

    AuthResponse refreshToken(String refreshToken);

    void logout(String email);
}
