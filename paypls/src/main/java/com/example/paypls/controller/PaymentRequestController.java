package com.example.paypls.controller;

import com.example.paypls.dto.request.CreatePaymentRequestDto;
import com.example.paypls.entity.PaymentRequest;
import com.example.paypls.exception.InvalidStateTransitionException;
import com.example.paypls.service.PaymentRequestService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requests")
public class PaymentRequestController {
    private final PaymentRequestService paymentRequestService;

    public PaymentRequestController( PaymentRequestService paymentRequestService) {
        this.paymentRequestService = paymentRequestService;
    }

    @PostMapping
    public PaymentRequest createPayment(@Valid @RequestBody CreatePaymentRequestDto createPaymentRequestDto){
        return paymentRequestService.createPaymentRequest(createPaymentRequestDto);
    }

    @PatchMapping("/{id}/approve")
    public PaymentRequest approve(@PathVariable Long id) throws InvalidStateTransitionException {
        return paymentRequestService.approveRequest(id);
    }

    @PatchMapping("/{id}/deny")
    public PaymentRequest deny(@PathVariable Long id) throws InvalidStateTransitionException {
        return paymentRequestService.denyRequest(id);
    }

    @PatchMapping("/{id}/confirm")
    public PaymentRequest confirm(@PathVariable Long id) throws InvalidStateTransitionException {
        return paymentRequestService.confirmRequest(id);
    }
}
