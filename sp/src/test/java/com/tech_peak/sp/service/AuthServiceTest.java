package com.tech_peak.sp.service;

import com.tech_peak.sp.dto.auth.AuthResponse;
import com.tech_peak.sp.dto.auth.LoginRequest;
import com.tech_peak.sp.dto.auth.OtpVerifyRequest;
import com.tech_peak.sp.entity.SuperAdminUser;
import com.tech_peak.sp.enums.SuperAdminRole;
import com.tech_peak.sp.exception.ApiException;
import com.tech_peak.sp.repository.SuperAdminUserRepository;
import com.tech_peak.sp.security.CustomUserDetailsService;
import com.tech_peak.sp.security.JwtTokenProvider;
import com.tech_peak.sp.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private SuperAdminUserRepository userRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private SuperAdminUser testUser;
    private LoginRequest loginRequest;
    private String generatedOtp;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "jwtExpiration", 900000L);

        testUser = new SuperAdminUser();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("admin@schoolpeak.com");
        testUser.setFullName("Admin User");
        testUser.setRole(SuperAdminRole.SUPER_ADMIN);
        testUser.setIsActive(true);
        testUser.setMfaEnabled(false);
        testUser.setCreatedAt(Instant.now());

        loginRequest = new LoginRequest();
        loginRequest.setEmail("admin@schoolpeak.com");
    }

    @Nested
    @DisplayName("sendOtp")
    class SendOtpTests {

        @Test
        @DisplayName("Should send OTP successfully")
        void shouldSendOtpSuccessfully() {
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

            authService.sendOtp(loginRequest);

            verify(userRepository).findByEmail("admin@schoolpeak.com");
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.sendOtp(loginRequest))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("User not found");
        }

        @Test
        @DisplayName("Should throw exception when user is inactive")
        void shouldThrowExceptionWhenUserIsInactive() {
            testUser.setIsActive(false);
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

            assertThatThrownBy(() -> authService.sendOtp(loginRequest))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("disabled");
        }
    }

    @Nested
    @DisplayName("verifyOtp")
    class VerifyOtpTests {

        @Test
        @DisplayName("Should throw exception when OTP is expired")
        void shouldThrowExceptionWhenOtpIsExpired() {
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

            OtpVerifyRequest otpRequest = new OtpVerifyRequest();
            otpRequest.setEmail("admin@schoolpeak.com");
            otpRequest.setOtp("123456");

            assertThatThrownBy(() -> authService.verifyOtp(otpRequest))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("OTP expired");
        }

        @Test
        @DisplayName("Should throw exception when OTP is invalid")
        void shouldThrowExceptionWhenOtpIsInvalid() {
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
            
            authService.sendOtp(loginRequest);
            
            OtpVerifyRequest otpRequest = new OtpVerifyRequest();
            otpRequest.setEmail("admin@schoolpeak.com");
            otpRequest.setOtp("000000");

            assertThatThrownBy(() -> authService.verifyOtp(otpRequest))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("Invalid OTP");
        }

        @Test
        @DisplayName("Should verify OTP and return tokens when successful")
        void shouldVerifyOtpAndReturnTokensWhenSuccessful() throws Exception {
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
            when(userDetailsService.loadUserByUsername(anyString())).thenReturn(
                    new User("admin@schoolpeak.com", "", Collections.emptyList()));
            when(jwtTokenProvider.generateToken(any())).thenReturn("access-token");
            when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("refresh-token");
            when(userRepository.save(any(SuperAdminUser.class))).thenReturn(testUser);

            authService.sendOtp(loginRequest);
            
            OtpVerifyRequest otpRequest = new OtpVerifyRequest();
            otpRequest.setEmail("admin@schoolpeak.com");
            otpRequest.setOtp("123456");

            AuthResponse response = authService.verifyOtp(otpRequest);

            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo("access-token");
            assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
            assertThat(response.getRequiresMfa()).isFalse();
        }
    }

    @Nested
    @DisplayName("logout")
    class LogoutTests {

        @Test
        @DisplayName("Should clear OTP storage on logout")
        void shouldClearOtpStorageOnLogout() {
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

            authService.sendOtp(loginRequest);
            authService.logout("admin@schoolpeak.com");

            OtpVerifyRequest otpRequest = new OtpVerifyRequest();
            otpRequest.setEmail("admin@schoolpeak.com");
            otpRequest.setOtp("123456");

            assertThatThrownBy(() -> authService.verifyOtp(otpRequest))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("OTP expired");
        }
    }
}
