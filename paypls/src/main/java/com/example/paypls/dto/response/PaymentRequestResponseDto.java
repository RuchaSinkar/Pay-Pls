package com.example.paypls.dto.response;

import com.example.paypls.enums.RequestStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class PaymentRequestResponseDto {
    private Long id;
    private Long childId;
    private Long parentId;
    private String payeeUpiId;
    private String payeeName;
    private BigDecimal amount;
    private String category;
    private RequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime respondedAt;
}