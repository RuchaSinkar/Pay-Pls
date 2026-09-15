package com.example.paypls.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class SpendRuleResponseDto {
    private Long id;
    private Long childId;
    private BigDecimal maxAutoApproveAmount;
    private BigDecimal dailyLimit;
    private String allowedCategories;
}