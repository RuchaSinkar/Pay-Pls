package com.example.paypls.controller;

import com.example.paypls.dto.request.CreatePaymentRequestDto;
import com.example.paypls.entity.PaymentRequest;
import com.example.paypls.exception.InvalidStateTransitionException;
import com.example.paypls.exception.UnauthorizedAccessException;
import com.example.paypls.security.CurrentUserProvider;
import com.example.paypls.service.PaymentRequestService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class PaymentRequestController {
    private final PaymentRequestService paymentRequestService;
    private final CurrentUserProvider currentUserProvider;

    public PaymentRequestController(PaymentRequestService paymentRequestService, CurrentUserProvider currentUserProvider) {
        this.paymentRequestService = paymentRequestService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping
    public PaymentRequest createPayment(@Valid @RequestBody CreatePaymentRequestDto createPaymentRequestDto){
        Long childId=currentUserProvider.getCurrentUser().getId();
        return paymentRequestService.createPaymentRequest(childId,createPaymentRequestDto);
    }

    @PatchMapping("/{id}/approve")
    public PaymentRequest approve(@PathVariable Long id) throws InvalidStateTransitionException, UnauthorizedAccessException {
        return paymentRequestService.approveRequest(id,currentUserProvider.getCurrentUser().getId());
    }

    @PatchMapping("/{id}/deny")
    public PaymentRequest deny(@PathVariable Long id) throws InvalidStateTransitionException, UnauthorizedAccessException {
        return paymentRequestService.denyRequest(id,currentUserProvider.getCurrentUser().getId());
    }

    @PatchMapping("/{id}/confirm")
    public PaymentRequest confirm(@PathVariable Long id) throws InvalidStateTransitionException, UnauthorizedAccessException {
        return paymentRequestService.confirmRequest(id,currentUserProvider.getCurrentUser().getId());
    }

//    @GetMapping("/child/{childId}")
//    public List<PaymentRequest> getForChild(@PathVariable Long childId) {
//        return paymentRequestService.getRequestsForChild(childId);
//    }
//
//    @GetMapping("/parent/{parentId}")
//    public List<PaymentRequest> getForParent(@PathVariable Long parentId) {
//        return paymentRequestService.getRequestsForParent(parentId);
//    }

    @GetMapping("/my-requests")
    public List<PaymentRequest> getMyRequestsAsChild() {
        Long childId = currentUserProvider.getCurrentUser().getId();
        return paymentRequestService.getRequestsForChild(childId);
    }

    @GetMapping("/my-approvals")
    public List<PaymentRequest> getMyRequestsAsParent() {
        Long parentId = currentUserProvider.getCurrentUser().getId();
        return paymentRequestService.getRequestsForParent(parentId);
    }

    @GetMapping("/{id}")
    public PaymentRequest getById(@PathVariable Long id) {
        return paymentRequestService.getRequestById(id);
    }

}