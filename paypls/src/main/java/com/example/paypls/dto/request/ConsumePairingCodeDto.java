package com.example.paypls.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ConsumePairingCodeDto {
    @NotBlank
    private String code;
    @NotNull
    private Long childId;
}
