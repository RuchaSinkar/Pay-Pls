package com.example.paypls.controller;

import com.example.paypls.dto.request.OtpRequestDto;
import com.example.paypls.dto.request.OtpVerifyDto;
import com.example.paypls.dto.response.AuthResponseDto;
import com.example.paypls.exception.InvalidStateTransitionException;
import com.example.paypls.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final OtpService otpService;

    @PostMapping("/otp/request")
    public String requestOtp(@Valid @RequestBody OtpRequestDto dto) throws InvalidStateTransitionException {
        otpService.requestOtp(dto);
        return "OTP sent to " + dto.getEmail();
    }

    @PostMapping("/otp/verify")
    public AuthResponseDto verifyOtp(@Valid @RequestBody OtpVerifyDto dto) throws InvalidStateTransitionException {
        return otpService.verifyOtp(dto);
    }
}