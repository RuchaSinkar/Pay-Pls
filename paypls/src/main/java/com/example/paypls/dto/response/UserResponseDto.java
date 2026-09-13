package com.example.paypls.dto.response;

import com.example.paypls.enums.UserRole;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class UserResponseDto {
    private Long id;
    private String name;
    private String phoneNumber;
    private UserRole role;
    private LocalDateTime createdAt;
}