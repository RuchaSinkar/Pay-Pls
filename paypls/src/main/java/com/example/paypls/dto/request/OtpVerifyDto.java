package com.example.paypls.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OtpVerifyDto {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String otpCode;
}