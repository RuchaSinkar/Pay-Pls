package com.example.paypls.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
@NoArgsConstructor
public class PairingCodeResponseDto {
    private String pairingCode;
    private LocalDateTime expiresAt;
}
