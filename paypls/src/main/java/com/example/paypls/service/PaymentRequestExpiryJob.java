package com.example.paypls.service;

import com.example.paypls.entity.PaymentRequest;
import com.example.paypls.enums.RequestStatus;
import com.example.paypls.repository.PaymentRequestRepository;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@AllArgsConstructor
public class PaymentRequestExpiryJob {

    private final PaymentRequestRepository paymentRequestRepository;

    @Scheduled(fixedRate = 15000) // runs every 15 seconds
    public void expireStaleRequests() {
        List<PaymentRequest> expired = paymentRequestRepository
                .findByStatusAndExpiresAtBefore(RequestStatus.PENDING, LocalDateTime.now());

        for (PaymentRequest request : expired) {
            request.setStatus(RequestStatus.EXPIRED);
            request.setRespondedAt(LocalDateTime.now());
        }

        paymentRequestRepository.saveAll(expired);
    }
}