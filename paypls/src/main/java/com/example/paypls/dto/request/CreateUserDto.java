package com.example.paypls.dto.request;

import com.example.paypls.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateUserDto {
    @NotBlank
    private String name;

    @NotBlank
    private String phoneNumber;

    @NotNull
    private UserRole role;
}