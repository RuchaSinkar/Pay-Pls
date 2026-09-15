package com.example.paypls.dto.request;

import com.example.paypls.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OtpRequestDto {
    @NotBlank
    @Email
    private String email;

    // only required for brand-new users — existing users can leave these blank
    private String name;
    private String phoneNumber;
    private UserRole role;
}