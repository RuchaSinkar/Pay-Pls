package com.example.paypls.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CreateSpendRuleDto {
    @NotNull
    private Long childId;

    @NotNull
    @PositiveOrZero
    private BigDecimal maxAutoApproveAmount;

    @NotNull
    @PositiveOrZero
    private BigDecimal dailyLimit;

    @NotBlank
    private String allowedCategories; // comma-separated, e.g. "GROCERY,TRANSPORT"
}