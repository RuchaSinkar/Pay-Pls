package com.example.paypls.service;

import com.example.paypls.dto.request.OtpRequestDto;
import com.example.paypls.dto.request.OtpVerifyDto;
import com.example.paypls.dto.response.AuthResponseDto;
import com.example.paypls.entity.OtpVerification;
import com.example.paypls.entity.User;
import com.example.paypls.exception.InvalidStateTransitionException;
import com.example.paypls.exception.ResourceNotFoundException;
import com.example.paypls.repository.OtpVerificationRepository;
import com.example.paypls.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpVerificationRepository otpVerificationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final JwtService jwtService;

    public void requestOtp(OtpRequestDto dto) throws InvalidStateTransitionException {
        // find or create the user
        Optional<User> existingUser = userRepository.findByEmail(dto.getEmail());
        User user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
        } else {
            // brand-new signup — name/phoneNumber/role must be present
            if (dto.getName() == null || dto.getPhoneNumber() == null || dto.getRole() == null) {
                throw new InvalidStateTransitionException("New users must provide name, phoneNumber, and role");
            }
            user = new User();
            user.setEmail(dto.getEmail());
            user.setName(dto.getName());
            user.setPhoneNumber(dto.getPhoneNumber());
            user.setRole(dto.getRole());
            userRepository.save(user);
        }

        // find or create the OTP row for this email
        Optional<OtpVerification> existingOtp = otpVerificationRepository.findByEmail(dto.getEmail());
        OtpVerification otpVerification = existingOtp.orElseGet(OtpVerification::new);
        otpVerification.setEmail(dto.getEmail());

        SecureRandom secureRandom = new SecureRandom();
        int number = secureRandom.nextInt(1_000_000);
        String code = String.format("%06d", number);

        otpVerification.setOtpCode(code);
        otpVerification.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otpVerification.setVerified(false);

        otpVerificationRepository.save(otpVerification);

        emailService.sendOtpEmail(dto.getEmail(), code);
    }

    public AuthResponseDto verifyOtp(OtpVerifyDto dto) throws InvalidStateTransitionException {
        OtpVerification otpVerification = otpVerificationRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("No OTP request found for this email"));

        if (otpVerification.isVerified()) {
            throw new InvalidStateTransitionException("This OTP has already been used");
        }
        if (!otpVerification.getOtpCode().equals(dto.getOtpCode())) {
            throw new InvalidStateTransitionException("Incorrect OTP code");
        }
        if (otpVerification.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidStateTransitionException("OTP has expired");
        }

        otpVerification.setVerified(true);
        otpVerificationRepository.save(otpVerification);

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtService.generateToken(user);

        AuthResponseDto response = new AuthResponseDto();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setName(user.getName());
        response.setRole(user.getRole().name());
        return response;
    }
}